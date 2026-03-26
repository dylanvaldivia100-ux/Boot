package com.bank.account.service.impl;

import com.bank.account.client.CreditClient;
import com.bank.account.dto.DebitCardPaymentRequestDto;
import com.bank.account.dto.DebitCardPaymentResponseDto;
import com.bank.account.dto.DebitCardRequestDto;
import com.bank.account.dto.DebitCardResponseDto;
import com.bank.account.event.DebitCardEvent;
import com.bank.account.event.DebitCardEventPublisher;
import com.bank.account.exception.AccountNotFoundException;
import com.bank.account.exception.BusinessRuleException;
import com.bank.account.exception.InsufficientBalanceException;
import com.bank.account.model.AccountType;
import com.bank.account.model.DebitCard;
import com.bank.account.model.DebitCardStatus;
import com.bank.account.model.Transaction;
import com.bank.account.model.TransactionType;
import com.bank.account.repository.BankAccountRepository;
import com.bank.account.repository.DebitCardRepository;
import com.bank.account.repository.TransactionRepository;
import com.bank.account.service.DebitCardService;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.stereotype.Service;
import reactor.adapter.rxjava.RxJava3Adapter;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Implementation of DebitCardService.
 * Handles card issuance, payment processing with account withdrawal rules,
 * Redis status caching, and Kafka event publishing.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class DebitCardServiceImpl implements DebitCardService {

    /** Redis key prefix for debit card status cache. */
    private static final String CARD_STATUS_PREFIX = "debit:card:status:";

    /** TTL for cached card status entries. */
    private static final Duration CACHE_TTL = Duration.ofMinutes(30);

    /** Bank account repository. */
    private final BankAccountRepository bankAccountRepository;

    /** Debit card repository. */
    private final DebitCardRepository debitCardRepository;

    /** Transaction repository to persist payment records. */
    private final TransactionRepository transactionRepository;

    /** Credit client to verify overdue debt before card issuance. */
    private final CreditClient creditClient;

    /** Reactive Redis template for card status caching. */
    private final ReactiveStringRedisTemplate redisTemplate;

    /** Kafka event publisher for debit card operations. */
    private final DebitCardEventPublisher eventPublisher;

    /** {@inheritDoc} */
    @Override
    public Single<DebitCardResponseDto> issueCard(final DebitCardRequestDto request) {
        log.info("Issuing debit card for accountId={} customerId={}",
                request.getAccountId(), request.getCustomerId());
        return RxJava3Adapter.monoToSingle(
                creditClient.hasOverdueDebt(request.getCustomerId())
                        .flatMap(hasOverdue -> {
                            if (Boolean.TRUE.equals(hasOverdue)) {
                                return Mono.error(new BusinessRuleException(
                                        "Customer has overdue debts and cannot be issued a debit card"));
                            }
                            return bankAccountRepository.findById(request.getAccountId());
                        })
                        .switchIfEmpty(Mono.error(
                                new AccountNotFoundException(
                                        "Account not found: " + request.getAccountId())))
                        .flatMap(account -> {
                            if (!"ACTIVE".equals(account.getStatus())) {
                                return Mono.error(new BusinessRuleException(
                                        "Cannot issue a debit card for an inactive account"));
                            }
                            if (!account.getCustomerId().equals(request.getCustomerId())) {
                                return Mono.error(new BusinessRuleException(
                                        "Account does not belong to customer: " + request.getCustomerId()));
                            }
                            return debitCardRepository.existsByAccountIdAndStatus(
                                    request.getAccountId(), DebitCardStatus.ACTIVE);
                        })
                        .flatMap(alreadyHasCard -> {
                            if (Boolean.TRUE.equals(alreadyHasCard)) {
                                return Mono.error(new BusinessRuleException(
                                        "Account already has an active debit card"));
                            }
                            DebitCard card = DebitCard.builder()
                                    .accountId(request.getAccountId())
                                    .customerId(request.getCustomerId())
                                    .cardNumber(generateCardNumber())
                                    .status(DebitCardStatus.ACTIVE)
                                    .expiryDate(LocalDate.now().plusYears(4))
                                    .createdAt(LocalDateTime.now())
                                    .updatedAt(LocalDateTime.now())
                                    .build();
                            return debitCardRepository.save(card);
                        })
                        .flatMap(saved -> cacheCardStatus(saved.getId(), DebitCardStatus.ACTIVE)
                                .thenReturn(saved))
                        .doOnNext(saved -> eventPublisher.publish(
                                DebitCardEvent.issued(
                                        saved.getId(),
                                        saved.getCardNumber(),
                                        saved.getAccountId(),
                                        saved.getCustomerId())))
                        .map(this::toDto));
    }

    /** {@inheritDoc} */
    @Override
    public Single<DebitCardPaymentResponseDto> pay(final DebitCardPaymentRequestDto request) {
        log.info("Debit card payment cardNumber={} amount={}",
                request.getCardNumber(), request.getAmount());
        return RxJava3Adapter.monoToSingle(
                resolveCardStatus(request.getCardNumber())
                        .flatMap(status -> {
                            if (status != DebitCardStatus.ACTIVE) {
                                return Mono.error(new BusinessRuleException(
                                        "Debit card is not active. Current status: " + status));
                            }
                            return debitCardRepository.findByCardNumber(request.getCardNumber());
                        })
                        .switchIfEmpty(Mono.error(
                                new BusinessRuleException(
                                        "Debit card not found: " + request.getCardNumber())))
                        .flatMap(card -> bankAccountRepository.findById(card.getAccountId())
                                .switchIfEmpty(Mono.error(
                                        new AccountNotFoundException(
                                                "Linked account not found: " + card.getAccountId())))
                                .flatMap(account -> {
                                    if (!"ACTIVE".equals(account.getStatus())) {
                                        return Mono.error(new BusinessRuleException(
                                                "Linked bank account is inactive"));
                                    }
                                    return validateAccountMovementRules(account)
                                            .flatMap(validAccount -> {
                                                BigDecimal commission = calculateCommission(validAccount);
                                                BigDecimal total = request.getAmount().add(commission);
                                                if (validAccount.getBalance().compareTo(total) < 0) {
                                                    return Mono.error(new InsufficientBalanceException(
                                                            "Insufficient balance. Required: " + total
                                                                    + ", Available: " + validAccount.getBalance()));
                                                }
                                                validAccount.setBalance(
                                                        validAccount.getBalance().subtract(total));
                                                validAccount.setCurrentMonthMovements(
                                                        validAccount.getCurrentMonthMovements() + 1);
                                                validAccount.setTotalTransactions(
                                                        validAccount.getTotalTransactions() + 1);
                                                validAccount.setUpdatedAt(LocalDateTime.now());

                                                BigDecimal balanceAfter = validAccount.getBalance();

                                                return bankAccountRepository.save(validAccount)
                                                        .flatMap(saved -> transactionRepository.save(
                                                                Transaction.builder()
                                                                        .accountId(saved.getId())
                                                                        .transactionType(TransactionType.WITHDRAWAL)
                                                                        .amount(request.getAmount())
                                                                        .commission(commission)
                                                                        .balanceAfter(balanceAfter)
                                                                        .description("[DEBIT CARD] "
                                                                                + (request.getDescription() != null
                                                                                ? request.getDescription() : ""))
                                                                        .transactionDate(LocalDateTime.now())
                                                                        .build()))
                                                        .doOnNext(tx -> eventPublisher.publish(
                                                                DebitCardEvent.payment(
                                                                        card.getId(),
                                                                        card.getCardNumber(),
                                                                        card.getAccountId(),
                                                                        card.getCustomerId(),
                                                                        request.getAmount(),
                                                                        balanceAfter)))
                                                        .map(tx -> DebitCardPaymentResponseDto.builder()
                                                                .transactionId(tx.getId())
                                                                .cardNumber(card.getCardNumber())
                                                                .accountId(card.getAccountId())
                                                                .amount(request.getAmount())
                                                                .commission(commission)
                                                                .balanceAfter(balanceAfter)
                                                                .description(tx.getDescription())
                                                                .paymentDate(tx.getTransactionDate())
                                                                .build());
                                            });
                                })));
    }

    /** {@inheritDoc} */
    @Override
    public Observable<DebitCardResponseDto> findByCustomerId(final String customerId) {
        return RxJava3Adapter.fluxToObservable(
                debitCardRepository.findByCustomerId(customerId).map(this::toDto));
    }

    /** {@inheritDoc} */
    @Override
    public Observable<DebitCardResponseDto> findByAccountId(final String accountId) {
        return RxJava3Adapter.fluxToObservable(
                debitCardRepository.findByAccountId(accountId).map(this::toDto));
    }

    /**
     * Resolves card status from Redis cache; falls back to MongoDB on miss.
     * @param cardNumber the card number to look up
     * @return Mono of DebitCardStatus
     */
    private Mono<DebitCardStatus> resolveCardStatus(final String cardNumber) {
        return debitCardRepository.findByCardNumber(cardNumber)
                .switchIfEmpty(Mono.error(
                        new BusinessRuleException("Debit card not found: " + cardNumber)))
                .flatMap(card -> {
                    String key = CARD_STATUS_PREFIX + card.getId();
                    return redisTemplate.hasKey(key)
                            .flatMap(cached -> {
                                if (Boolean.TRUE.equals(cached)) {
                                    return redisTemplate.opsForValue().get(key)
                                            .map(DebitCardStatus::valueOf);
                                }
                                return cacheCardStatus(card.getId(), card.getStatus())
                                        .thenReturn(card.getStatus());
                            });
                });
    }

    /**
     * Stores the card status in Redis with the configured TTL.
     * @param cardId card identifier (used as cache key suffix)
     * @param status current card status
     * @return Mono signalling completion
     */
    private Mono<Void> cacheCardStatus(
            final String cardId, final DebitCardStatus status) {
        String key = CARD_STATUS_PREFIX + cardId;
        return redisTemplate.opsForValue()
                .set(key, status.name(), CACHE_TTL)
                .doOnSuccess(ok -> log.debug("Cached status={} for cardId={}", status, cardId))
                .then();
    }

    /**
     * Validates movement rules for the account type before processing a payment.
     * Reuses the same rules as standard withdrawals (SAVINGS limit, FIXED_TERM day).
     * @param account the bank account to validate
     * @return Mono of the validated account or an error
     */
    private Mono<com.bank.account.model.BankAccount> validateAccountMovementRules(
            final com.bank.account.model.BankAccount account) {
        if (account.getAccountType() == AccountType.SAVINGS) {
            int limit = account.getMonthlyMovementLimit() != null
                    ? account.getMonthlyMovementLimit() : 5;
            int current = account.getCurrentMonthMovements() != null
                    ? account.getCurrentMonthMovements() : 0;
            if (current >= limit) {
                return Mono.error(new BusinessRuleException(
                        "Monthly movement limit of " + limit + " reached for this account"));
            }
        }
        if (account.getAccountType() == AccountType.FIXED_TERM) {
            int today = LocalDate.now().getDayOfMonth();
            int allowed = account.getAllowedMovementDay() != null
                    ? account.getAllowedMovementDay() : 1;
            if (today != allowed) {
                return Mono.error(new BusinessRuleException(
                        "Fixed term account only allows movements on day " + allowed));
            }
            int movements = account.getCurrentMonthMovements() != null
                    ? account.getCurrentMonthMovements() : 0;
            if (movements >= 1) {
                return Mono.error(new BusinessRuleException(
                        "Fixed term account allows only one movement per month"));
            }
        }
        return Mono.just(account);
    }

    /**
     * Calculates commission based on the number of transactions performed this month.
     * @param account the bank account
     * @return commission amount (zero if within free limit)
     */
    private BigDecimal calculateCommission(
            final com.bank.account.model.BankAccount account) {
        int total = account.getTotalTransactions() != null
                ? account.getTotalTransactions() : 0;
        int freeLimit = account.getFreeTransactionsLimit() != null
                ? account.getFreeTransactionsLimit() : 5;
        if (total >= freeLimit) {
            return account.getCommissionPerTransaction() != null
                    ? account.getCommissionPerTransaction() : BigDecimal.ZERO;
        }
        return BigDecimal.ZERO;
    }

    /**
     * Generates a random 16-character numeric card number.
     * @return card number string
     */
    private String generateCardNumber() {
        return UUID.randomUUID().toString()
                .replace("-", "")
                .substring(0, 16)
                .toUpperCase();
    }

    /**
     * Maps a DebitCard entity to its response DTO.
     * @param card debit card entity
     * @return populated response DTO
     */
    private DebitCardResponseDto toDto(final DebitCard card) {
        return DebitCardResponseDto.builder()
                .id(card.getId())
                .accountId(card.getAccountId())
                .customerId(card.getCustomerId())
                .cardNumber(card.getCardNumber())
                .status(card.getStatus())
                .expiryDate(card.getExpiryDate())
                .createdAt(card.getCreatedAt())
                .updatedAt(card.getUpdatedAt())
                .build();
    }
}