package com.bank.yanki.service.impl;

import com.bank.yanki.dto.LinkDebitCardRequestDto;
import com.bank.yanki.dto.WalletRequestDto;
import com.bank.yanki.dto.WalletResponseDto;
import com.bank.yanki.event.YankiDebitCardLinkRequestEvent;
import com.bank.yanki.exception.DuplicateWalletException;
import com.bank.yanki.exception.WalletNotFoundException;
import com.bank.yanki.model.Wallet;
import com.bank.yanki.model.WalletStatus;
import com.bank.yanki.repository.WalletRepository;
import com.bank.yanki.service.WalletService;
import com.bank.yanki.service.YankiEventPublisher;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.reactivex.rxjava3.core.Single;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.stereotype.Service;
import reactor.adapter.rxjava.RxJava3Adapter;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Wallet lifecycle service with Redis caching.
 * All reactive MongoDB calls are adapted to RxJava3 via {@link RxJava3Adapter}.
 * Wallet lookups by phone number are cached in Redis to accelerate payment routing.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class WalletServiceImpl implements WalletService {

    /** Redis key prefix for wallet cache entries keyed by phone number. */
    private static final String WALLET_PHONE_PREFIX = "yanki:wallet:phone:";

    /** Redis key prefix for wallet cache entries keyed by wallet id. */
    private static final String WALLET_ID_PREFIX = "yanki:wallet:id:";

    /** Wallet repository. */
    private final WalletRepository walletRepository;

    /**
     * Reactive Redis template — autoconfigured by Spring Boot.
     * No RedisConfig bean required.
     */
    private final ReactiveStringRedisTemplate redisTemplate;

    /** Kafka event publisher. */
    private final YankiEventPublisher eventPublisher;

    /** JSON mapper for Redis serialization. */
    private final ObjectMapper objectMapper;

    /** Cache TTL in minutes, injected from config-server. */
    @Value("${yanki.cache.wallet-ttl-minutes:10}")
    private long walletCacheTtlMinutes;

    /** {@inheritDoc} */
    @Override
    public Single<WalletResponseDto> create(final WalletRequestDto request) {
        log.info("Creating wallet for phone={} document={}", request.getPhoneNumber(),
                request.getDocumentNumber());

        // Validate uniqueness constraints using reactive Streams
        Mono<WalletResponseDto> creation = Mono.zip(
                        walletRepository.existsByPhoneNumber(request.getPhoneNumber()),
                        walletRepository.existsByDocumentNumber(request.getDocumentNumber()),
                        walletRepository.existsByImei(request.getImei()))
                .flatMap(tuple -> {
                    // Use Streams API to collect violations into a readable message
                    java.util.stream.Stream<String> violations = java.util.stream.Stream.of(
                            tuple.getT1() ? "Phone number already registered" : null,
                            tuple.getT2() ? "Document number already registered" : null,
                            tuple.getT3() ? "IMEI already registered" : null
                    ).filter(java.util.Objects::nonNull);

                    return violations.findFirst()
                            .<Mono<WalletResponseDto>>map(msg ->
                                    Mono.error(new DuplicateWalletException(msg)))
                            .orElseGet(() -> saveNewWallet(request));
                });

        return RxJava3Adapter.monoToSingle(creation);
    }

    private Mono<WalletResponseDto> saveNewWallet(final WalletRequestDto request) {
        Wallet wallet = Wallet.builder()
                .documentType(request.getDocumentType())
                .documentNumber(request.getDocumentNumber())
                .phoneNumber(request.getPhoneNumber())
                .imei(request.getImei())
                .email(request.getEmail())
                .status(WalletStatus.ACTIVE)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        return walletRepository.save(wallet)
                .flatMap(saved -> cacheWallet(saved).thenReturn(saved))
                .map(this::toDto);
    }

    /** {@inheritDoc} */
    @Override
    public Single<WalletResponseDto> findById(final String id) {
        return RxJava3Adapter.monoToSingle(
                getCachedById(id)
                        .switchIfEmpty(
                                walletRepository.findById(id)
                                        .switchIfEmpty(Mono.error(
                                                new WalletNotFoundException(
                                                        "Wallet not found: " + id)))
                                        .flatMap(w -> cacheWallet(w).thenReturn(w)))
                        .map(this::toDto));
    }

    /** {@inheritDoc} */
    @Override
    public Single<WalletResponseDto> findByPhoneNumber(final String phoneNumber) {
        return RxJava3Adapter.monoToSingle(
                getCachedByPhone(phoneNumber)
                        .switchIfEmpty(
                                walletRepository.findByPhoneNumber(phoneNumber)
                                        .switchIfEmpty(Mono.error(
                                                new WalletNotFoundException(
                                                        "Wallet not found for phone: "
                                                                + phoneNumber)))
                                        .flatMap(w -> cacheWallet(w).thenReturn(w)))
                        .map(this::toDto));
    }

    /** {@inheritDoc} */
    @Override
    public Single<WalletResponseDto> linkDebitCard(final String walletId,
                                                    final LinkDebitCardRequestDto request) {
        log.info("Linking debit card={} to walletId={}", request.getDebitCardNumber(), walletId);

        return RxJava3Adapter.monoToSingle(
                walletRepository.findById(walletId)
                        .switchIfEmpty(Mono.error(
                                new WalletNotFoundException("Wallet not found: " + walletId)))
                        .flatMap(wallet -> {
                            wallet.setLinkedDebitCardNumber(request.getDebitCardNumber());
                            wallet.setStatus(WalletStatus.LINKING_CARD);
                            wallet.setUpdatedAt(LocalDateTime.now());
                            return walletRepository.save(wallet);
                        })
                        .flatMap(saved -> {
                            // Publish async request to account-service via Kafka
                            eventPublisher.publishDebitCardLinkRequest(
                                    YankiDebitCardLinkRequestEvent.builder()
                                            .walletId(saved.getId())
                                            .debitCardNumber(request.getDebitCardNumber())
                                            .build());
                            return cacheWallet(saved).thenReturn(saved);
                        })
                        .map(this::toDto));
    }

    /** {@inheritDoc} */
    @Override
    public void applyDebitCardLinkResult(final String walletId, final String accountId,
                                          final String cardNumber, final boolean success,
                                          final String errorMessage) {
        walletRepository.findById(walletId)
                .flatMap(wallet -> {
                    if (success) {
                        log.info("Debit card linked — walletId={} accountId={}", walletId, accountId);
                        wallet.setLinkedAccountId(accountId);
                        wallet.setStatus(WalletStatus.ACTIVE);
                    } else {
                        log.warn("Debit card link failed — walletId={} reason={}", walletId, errorMessage);
                        wallet.setLinkedDebitCardNumber(null);
                        wallet.setStatus(WalletStatus.ACTIVE);
                    }
                    wallet.setUpdatedAt(LocalDateTime.now());
                    return walletRepository.save(wallet);
                })
                .flatMap(saved -> evictCache(saved).thenReturn(saved))
                .flatMap(saved -> cacheWallet(saved).thenReturn(saved))
                .subscribe(
                        w -> log.debug("Wallet {} updated after debit card link result", walletId),
                        err -> log.error("Failed to apply debit card link result: {}", err.getMessage()));
    }

    // ── Redis helpers ──────────────────────────────────────────────────────────

    /**
     * Caches the wallet keyed by both phone number and id.
     *
     * @param wallet wallet to cache
     * @return Mono completing when both cache entries are set
     */
    private Mono<Void> cacheWallet(final Wallet wallet) {
        try {
            String json = objectMapper.writeValueAsString(wallet);
            Duration ttl = Duration.ofMinutes(walletCacheTtlMinutes);
            return Mono.when(
                    redisTemplate.opsForValue()
                            .set(WALLET_PHONE_PREFIX + wallet.getPhoneNumber(), json, ttl),
                    redisTemplate.opsForValue()
                            .set(WALLET_ID_PREFIX + wallet.getId(), json, ttl));
        } catch (JsonProcessingException ex) {
            log.warn("Could not cache wallet {}: {}", wallet.getId(), ex.getMessage());
            return Mono.empty();
        }
    }

    /**
     * Evicts both cache entries for a wallet before refreshing them.
     *
     * @param wallet wallet whose cache entries should be removed
     * @return Mono completing when both keys are deleted
     */
    private Mono<Void> evictCache(final Wallet wallet) {
        return Mono.when(
                redisTemplate.delete(WALLET_PHONE_PREFIX + wallet.getPhoneNumber()),
                redisTemplate.delete(WALLET_ID_PREFIX + wallet.getId()));
    }

    private Mono<Wallet> getCachedByPhone(final String phoneNumber) {
        return redisTemplate.opsForValue()
                .get(WALLET_PHONE_PREFIX + phoneNumber)
                .flatMap(json -> deserialize(json, phoneNumber));
    }

    private Mono<Wallet> getCachedById(final String id) {
        return redisTemplate.opsForValue()
                .get(WALLET_ID_PREFIX + id)
                .flatMap(json -> deserialize(json, id));
    }

    private Mono<Wallet> deserialize(final String json, final String key) {
        try {
            return Mono.just(objectMapper.readValue(json, Wallet.class));
        } catch (JsonProcessingException ex) {
            log.warn("Cache deserialization error for key {}: {}", key, ex.getMessage());
            return Mono.empty();
        }
    }

    // ── Mapping ────────────────────────────────────────────────────────────────

    private WalletResponseDto toDto(final Wallet wallet) {
        String maskedCard = wallet.getLinkedDebitCardNumber() != null
                ? maskCardNumber(wallet.getLinkedDebitCardNumber())
                : null;

        return WalletResponseDto.builder()
                .id(wallet.getId())
                .documentType(wallet.getDocumentType())
                .documentNumber(wallet.getDocumentNumber())
                .phoneNumber(wallet.getPhoneNumber())
                .imei(wallet.getImei())
                .email(wallet.getEmail())
                .balance(wallet.getBalance())
                .linkedDebitCardNumber(maskedCard)
                .linkedToDebitCard(wallet.getLinkedAccountId() != null)
                .status(wallet.getStatus())
                .createdAt(wallet.getCreatedAt())
                .updatedAt(wallet.getUpdatedAt())
                .build();
    }

    /** Masks all but the last 4 digits of the card number for display. */
    private String maskCardNumber(final String cardNumber) {
        if (cardNumber == null || cardNumber.length() < 4) {
            return cardNumber;
        }
        return "*".repeat(cardNumber.length() - 4)
                + cardNumber.substring(cardNumber.length() - 4);
    }
}
