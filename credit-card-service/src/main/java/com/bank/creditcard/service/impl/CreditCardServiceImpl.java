package com.bank.creditcard.service.impl;

import com.bank.creditcard.client.CreditClient;
import com.bank.creditcard.dto.CreditCardRequestDto;
import com.bank.creditcard.dto.CreditCardResponseDto;
import com.bank.creditcard.exception.BusinessRuleException;
import com.bank.creditcard.exception.CreditCardNotFoundException;
import com.bank.creditcard.model.CreditCard;
import com.bank.creditcard.repository.CreditCardRepository;
import com.bank.creditcard.service.CreditCardService;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.adapter.rxjava.RxJava3Adapter;
import reactor.core.publisher.Mono;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/** Credit card service implementation using RxJava3. */
@Service
@RequiredArgsConstructor
@Slf4j
public class CreditCardServiceImpl implements CreditCardService {

    /** Credit card repository. */
    private final CreditCardRepository creditCardRepository;

    private final CreditClient creditClient;
    /** {@inheritDoc} */
    @Override
    public Observable<CreditCardResponseDto> findAll() {
        return RxJava3Adapter.fluxToObservable(
            creditCardRepository.findAll().map(this::toDto));
    }

    /** {@inheritDoc} */
    @Override
    public Single<CreditCardResponseDto> findById(final String id) {
        return RxJava3Adapter.monoToSingle(
            creditCardRepository.findById(id)
                .switchIfEmpty(Mono.error(
                    new CreditCardNotFoundException("Card not found: " + id)))
                .map(this::toDto));
    }

    /** {@inheritDoc} */
    @Override
    public Observable<CreditCardResponseDto> findByCustomerId(final String customerId) {
        return RxJava3Adapter.fluxToObservable(
            creditCardRepository.findByCustomerId(customerId).map(this::toDto));
    }

    /** {@inheritDoc} */
    @Override
    public Single<CreditCardResponseDto> create(final CreditCardRequestDto req) {
        log.info("Creating {} card for customer={}", req.getCardType(), req.getCustomerId());
        return RxJava3Adapter.monoToSingle(
                creditClient.hasOverdueDebt(req.getCustomerId())
                        .flatMap(hasOverdue -> {
                            if (Boolean.TRUE.equals(hasOverdue)) {
                                return Mono.error(new BusinessRuleException(
                                        "Customer has overdue debts and cannot acquire new credit cards"));
                            }
                            CreditCard card = CreditCard.builder()
                                    .customerId(req.getCustomerId())
                                    .cardType(req.getCardType())
                                    .cardNumber(UUID.randomUUID().toString()
                                            .replace("-", "").substring(0, 16).toUpperCase())
                                    .creditLimit(req.getCreditLimit())
                                    .availableCredit(req.getCreditLimit())
                                    .consumedAmount(BigDecimal.ZERO)
                                    .expiryDate(req.getExpiryDate())
                                    .status("ACTIVE")
                                    .createdAt(LocalDateTime.now())
                                    .updatedAt(LocalDateTime.now())
                                    .build();
                            return creditCardRepository.save(card);
                        })
                        .map(this::toDto));
    }

    /** {@inheritDoc} */
    @Override
    public Single<CreditCardResponseDto> update(final String id, final CreditCardRequestDto req) {
        return RxJava3Adapter.monoToSingle(
            creditCardRepository.findById(id)
                .switchIfEmpty(Mono.error(
                    new CreditCardNotFoundException("Card not found: " + id)))
                .flatMap(existing -> {
                    existing.setCreditLimit(req.getCreditLimit());
                    existing.setExpiryDate(req.getExpiryDate());
                    existing.setUpdatedAt(LocalDateTime.now());
                    return creditCardRepository.save(existing);
                })
                .map(this::toDto));
    }

    /** {@inheritDoc} */
    @Override
    public Completable delete(final String id) {
        return RxJava3Adapter.monoToCompletable(
            creditCardRepository.findById(id)
                .switchIfEmpty(Mono.error(
                    new CreditCardNotFoundException("Card not found: " + id)))
                .flatMap(c -> creditCardRepository.deleteById(id)));
    }

    /**
     * Maps CreditCard to DTO.
     * @param c card entity
     * @return DTO
     */
    private CreditCardResponseDto toDto(final CreditCard c) {
        return CreditCardResponseDto.builder()
            .id(c.getId()).customerId(c.getCustomerId())
            .cardType(c.getCardType()).cardNumber(c.getCardNumber())
            .creditLimit(c.getCreditLimit()).availableCredit(c.getAvailableCredit())
            .consumedAmount(c.getConsumedAmount()).expiryDate(c.getExpiryDate())
            .status(c.getStatus()).createdAt(c.getCreatedAt()).updatedAt(c.getUpdatedAt())
            .build();
    }
}
