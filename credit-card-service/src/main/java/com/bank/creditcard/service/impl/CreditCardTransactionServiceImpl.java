package com.bank.creditcard.service.impl;

import com.bank.creditcard.dto.CreditCardTransactionRequestDto;
import com.bank.creditcard.dto.CreditCardTransactionResponseDto;
import com.bank.creditcard.exception.BusinessRuleException;
import com.bank.creditcard.exception.CreditCardNotFoundException;
import com.bank.creditcard.exception.InsufficientCreditException;
import com.bank.creditcard.model.CreditCardTransaction;
import com.bank.creditcard.model.CreditCardTransactionType;
import com.bank.creditcard.repository.CreditCardRepository;
import com.bank.creditcard.repository.CreditCardTransactionRepository;
import com.bank.creditcard.service.CreditCardTransactionService;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.adapter.rxjava.RxJava3Adapter;
import reactor.core.publisher.Mono;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Credit card transaction service with consume, pay and last-10 report. */
@Service
@RequiredArgsConstructor
@Slf4j
public class CreditCardTransactionServiceImpl implements CreditCardTransactionService {

    /** Credit card repository. */
    private final CreditCardRepository creditCardRepository;

    /** Transaction repository. */
    private final CreditCardTransactionRepository transactionRepository;

    /** {@inheritDoc} */
    @Override
    public Single<CreditCardTransactionResponseDto> consume(
            final CreditCardTransactionRequestDto req) {
        log.info("Consuming {} on card={}", req.getAmount(), req.getCreditCardId());
        return RxJava3Adapter.monoToSingle(
            creditCardRepository.findById(req.getCreditCardId())
                .switchIfEmpty(Mono.error(
                    new CreditCardNotFoundException("Card not found: " + req.getCreditCardId())))
                .flatMap(card -> {
                    if (!"ACTIVE".equals(card.getStatus())) {
                        return Mono.error(new BusinessRuleException("Card is not active"));
                    }
                    if (card.getAvailableCredit().compareTo(req.getAmount()) < 0) {
                        return Mono.error(new InsufficientCreditException(
                            "Insufficient credit. Available: " + card.getAvailableCredit()));
                    }
                    card.setAvailableCredit(card.getAvailableCredit().subtract(req.getAmount()));
                    card.setConsumedAmount(card.getConsumedAmount().add(req.getAmount()));
                    card.setUpdatedAt(LocalDateTime.now());
                    return creditCardRepository.save(card)
                        .flatMap(saved -> transactionRepository.save(buildTx(
                            saved.getId(), CreditCardTransactionType.CONSUMPTION,
                            req.getAmount(), saved.getAvailableCredit(), req.getDescription())));
                })
                .map(this::toDto));
    }

    /** {@inheritDoc} */
    @Override
    public Single<CreditCardTransactionResponseDto> pay(
            final CreditCardTransactionRequestDto req) {
        log.info("Payment {} on card={}", req.getAmount(), req.getCreditCardId());
        return RxJava3Adapter.monoToSingle(
            creditCardRepository.findById(req.getCreditCardId())
                .switchIfEmpty(Mono.error(
                    new CreditCardNotFoundException("Card not found: " + req.getCreditCardId())))
                .flatMap(card -> {
                    if (!"ACTIVE".equals(card.getStatus())) {
                        return Mono.error(new BusinessRuleException("Card is not active"));
                    }
                    card.setAvailableCredit(card.getAvailableCredit().add(req.getAmount()));
                    card.setConsumedAmount(
                        card.getConsumedAmount().subtract(req.getAmount()).max(BigDecimal.ZERO));
                    card.setUpdatedAt(LocalDateTime.now());
                    return creditCardRepository.save(card)
                        .flatMap(saved -> transactionRepository.save(buildTx(
                            saved.getId(), CreditCardTransactionType.PAYMENT,
                            req.getAmount(), saved.getAvailableCredit(), req.getDescription())));
                })
                .map(this::toDto));
    }

    /** {@inheritDoc} */
    @Override
    public Observable<CreditCardTransactionResponseDto> findByCreditCardId(
            final String creditCardId) {
        return RxJava3Adapter.fluxToObservable(
            transactionRepository.findByCreditCardIdOrderByTransactionDateDesc(creditCardId)
                .map(this::toDto));
    }

    /** {@inheritDoc} */
    @Override
    public Observable<CreditCardTransactionResponseDto> findLast10ByCreditCardId(
            final String creditCardId) {
        return RxJava3Adapter.fluxToObservable(
            transactionRepository.findTop10ByCreditCardIdOrderByTransactionDateDesc(creditCardId)
                .map(this::toDto));
    }

    /**
     * Builds CreditCardTransaction entity.
     * @param cardId card ID
     * @param type transaction type
     * @param amount amount
     * @param availableAfter credit after transaction
     * @param description description
     * @return entity
     */
    private CreditCardTransaction buildTx(
            final String cardId,
            final CreditCardTransactionType type,
            final BigDecimal amount,
            final BigDecimal availableAfter,
            final String description) {
        return CreditCardTransaction.builder()
            .creditCardId(cardId).transactionType(type)
            .amount(amount).availableCreditAfter(availableAfter)
            .description(description).transactionDate(LocalDateTime.now())
            .build();
    }

    /**
     * Maps CreditCardTransaction to DTO.
     * @param t transaction entity
     * @return DTO
     */
    private CreditCardTransactionResponseDto toDto(final CreditCardTransaction t) {
        return CreditCardTransactionResponseDto.builder()
            .id(t.getId()).creditCardId(t.getCreditCardId())
            .transactionType(t.getTransactionType()).amount(t.getAmount())
            .availableCreditAfter(t.getAvailableCreditAfter())
            .description(t.getDescription()).transactionDate(t.getTransactionDate())
            .build();
    }
}
