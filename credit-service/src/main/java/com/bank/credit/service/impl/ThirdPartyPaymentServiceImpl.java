package com.bank.credit.service.impl;

import com.bank.credit.client.CustomerClient;
import com.bank.credit.dto.ThirdPartyPaymentRequestDto;
import com.bank.credit.dto.ThirdPartyPaymentResponseDto;
import com.bank.credit.event.CreditEventPublisher;
import com.bank.credit.event.ThirdPartyCreditPaymentEvent;
import com.bank.credit.exception.BusinessRuleException;
import com.bank.credit.exception.CreditNotFoundException;
import com.bank.credit.model.ThirdPartyPayment;
import com.bank.credit.repository.CreditRepository;
import com.bank.credit.repository.ThirdPartyPaymentRepository;
import com.bank.credit.service.OverdueDebtService;
import com.bank.credit.service.ThirdPartyPaymentService;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.adapter.rxjava.RxJava3Adapter;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Implementation of ThirdPartyPaymentService.
 * Validates payer and credit, processes payment, refreshes overdue cache,
 * and publishes a domain event to Kafka.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ThirdPartyPaymentServiceImpl implements ThirdPartyPaymentService {

    /** Credit repository for reading and updating credit balance. */
    private final CreditRepository creditRepository;

    /** Third-party payment repository for persisting payment records. */
    private final ThirdPartyPaymentRepository thirdPartyPaymentRepository;

    /** Customer client to verify payer identity. */
    private final CustomerClient customerClient;

    /** Overdue debt service to refresh cache after payment. */
    private final OverdueDebtService overdueDebtService;

    /** Kafka event publisher for third-party payment events. */
    private final CreditEventPublisher eventPublisher;

    /** {@inheritDoc} */
    @Override
    public Single<ThirdPartyPaymentResponseDto> makeThirdPartyPayment(
            final ThirdPartyPaymentRequestDto request) {
        log.info("Third-party payment: payerId={} creditId={} amount={}",
                request.getPayerId(), request.getCreditId(), request.getAmount());

        return RxJava3Adapter.monoToSingle(
                customerClient.verifyCustomerExists(request.getPayerId())
                        .flatMap(payerExists -> {
                            if (Boolean.FALSE.equals(payerExists)) {
                                return Mono.error(new BusinessRuleException(
                                        "Payer customer is inactive: " + request.getPayerId()));
                            }
                            return creditRepository.findById(request.getCreditId());
                        })
                        .switchIfEmpty(Mono.error(
                                new CreditNotFoundException("Credit not found: " + request.getCreditId())))
                        .flatMap(credit -> {
                            if (request.getPayerId().equals(credit.getCustomerId())) {
                                return Mono.error(new BusinessRuleException(
                                        "Use the standard payment endpoint to pay your own credit"));
                            }
                            if (!"ACTIVE".equals(credit.getStatus())) {
                                return Mono.error(new BusinessRuleException(
                                        "Credit is not active: " + request.getCreditId()));
                            }
                            if (credit.getRemainingBalance().compareTo(BigDecimal.ZERO) <= 0) {
                                return Mono.error(new BusinessRuleException(
                                        "Credit is already fully paid: " + request.getCreditId()));
                            }
                            if (request.getAmount().compareTo(credit.getRemainingBalance()) > 0) {
                                return Mono.error(new BusinessRuleException(
                                        "Payment amount exceeds remaining balance of "
                                                + credit.getRemainingBalance()));
                            }

                            BigDecimal newBalance = credit.getRemainingBalance()
                                    .subtract(request.getAmount())
                                    .max(BigDecimal.ZERO);
                            credit.setRemainingBalance(newBalance);
                            if (newBalance.compareTo(BigDecimal.ZERO) == 0) {
                                credit.setStatus("PAID");
                            }
                            credit.setUpdatedAt(LocalDateTime.now());

                            String ownerId = credit.getCustomerId();

                            return creditRepository.save(credit)
                                    .flatMap(saved -> thirdPartyPaymentRepository.save(
                                            ThirdPartyPayment.builder()
                                                    .payerId(request.getPayerId())
                                                    .creditId(saved.getId())
                                                    .creditOwnerId(ownerId)
                                                    .amount(request.getAmount())
                                                    .remainingBalanceAfter(newBalance)
                                                    .description(request.getDescription())
                                                    .paymentDate(LocalDateTime.now())
                                                    .build()))
                                    .doOnNext(payment -> {
                                        overdueDebtService.refreshCache(ownerId)
                                                .subscribe(
                                                        v -> { },
                                                        err -> log.warn(
                                                                "Cache refresh failed for ownerId={}: {}",
                                                                ownerId, err.getMessage()));
                                        eventPublisher.publishPaymentEvent(
                                                ThirdPartyCreditPaymentEvent.of(
                                                        payment.getId(),
                                                        payment.getPayerId(),
                                                        payment.getCreditId(),
                                                        payment.getCreditOwnerId(),
                                                        payment.getAmount(),
                                                        payment.getRemainingBalanceAfter()));
                                    });
                        })
                        .map(this::toDto));
    }

    /** {@inheritDoc} */
    @Override
    public Observable<ThirdPartyPaymentResponseDto> findByPayerId(final String payerId) {
        return RxJava3Adapter.fluxToObservable(
                thirdPartyPaymentRepository
                        .findByPayerIdOrderByPaymentDateDesc(payerId)
                        .map(this::toDto));
    }

    /** {@inheritDoc} */
    @Override
    public Observable<ThirdPartyPaymentResponseDto> findByCreditId(final String creditId) {
        return RxJava3Adapter.fluxToObservable(
                thirdPartyPaymentRepository
                        .findByCreditIdOrderByPaymentDateDesc(creditId)
                        .map(this::toDto));
    }

    /**
     * Maps a ThirdPartyPayment entity to its response DTO.
     * @param p payment entity
     * @return populated response DTO
     */
    private ThirdPartyPaymentResponseDto toDto(final ThirdPartyPayment p) {
        return ThirdPartyPaymentResponseDto.builder()
                .id(p.getId())
                .payerId(p.getPayerId())
                .creditId(p.getCreditId())
                .creditOwnerId(p.getCreditOwnerId())
                .amount(p.getAmount())
                .remainingBalanceAfter(p.getRemainingBalanceAfter())
                .description(p.getDescription())
                .paymentDate(p.getPaymentDate())
                .build();
    }
}