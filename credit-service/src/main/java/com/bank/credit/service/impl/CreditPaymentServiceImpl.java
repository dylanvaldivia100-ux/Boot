package com.bank.credit.service.impl;

import com.bank.credit.dto.PaymentRequestDto;
import com.bank.credit.dto.PaymentResponseDto;
import com.bank.credit.exception.BusinessRuleException;
import com.bank.credit.exception.CreditNotFoundException;
import com.bank.credit.model.CreditPayment;
import com.bank.credit.repository.CreditPaymentRepository;
import com.bank.credit.repository.CreditRepository;
import com.bank.credit.service.CreditPaymentService;
import com.bank.credit.service.OverdueDebtService;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.adapter.rxjava.RxJava3Adapter;
import reactor.core.publisher.Mono;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Credit payment service implementation using reactive streams. */
@Service
@RequiredArgsConstructor
@Slf4j
public class CreditPaymentServiceImpl implements CreditPaymentService {

    /** Credit repository. */
    private final CreditRepository creditRepository;

    /** Credit payment repository. */
    private final CreditPaymentRepository creditPaymentRepository;

    private final OverdueDebtService overdueDebtService;
    /** {@inheritDoc} */
    @Override
    public Single<PaymentResponseDto> makePayment(final PaymentRequestDto req) {
        log.info("Payment {} for credit={}", req.getAmount(), req.getCreditId());
        return RxJava3Adapter.monoToSingle(
            creditRepository.findById(req.getCreditId())
                .switchIfEmpty(Mono.error(
                    new CreditNotFoundException("Credit not found: " + req.getCreditId())))
                .flatMap(credit -> {
                    if (!"ACTIVE".equals(credit.getStatus())) {
                        return Mono.error(new BusinessRuleException("Credit is not active"));
                    }
                    if (credit.getRemainingBalance().compareTo(BigDecimal.ZERO) <= 0) {
                        return Mono.error(new BusinessRuleException("Credit already paid"));
                    }
                    BigDecimal newBalance = credit.getRemainingBalance()
                        .subtract(req.getAmount()).max(BigDecimal.ZERO);
                    credit.setRemainingBalance(newBalance);
                    if (newBalance.compareTo(BigDecimal.ZERO) == 0) {
                        credit.setStatus("PAID");
                    }
                    credit.setUpdatedAt(LocalDateTime.now());
                    BigDecimal finalBalance = newBalance;
                    return creditRepository.save(credit)
                            .flatMap(saved -> creditPaymentRepository.save(
                                            CreditPayment.builder()
                                                    .creditId(saved.getId())
                                                    .amount(req.getAmount())
                                                    .remainingBalanceAfter(finalBalance)
                                                    .description(req.getDescription())
                                                    .paymentDate(LocalDateTime.now())
                                                    .build())
                                    .doOnSuccess(payment -> overdueDebtService
                                            .refreshCache(credit.getCustomerId())
                                            .subscribe(
                                                    v -> { },
                                                    err -> log.warn("Cache refresh failed after payment for customer={}: {}",
                                                            credit.getCustomerId(), err.getMessage()))));
                })
                .map(this::toDto));
    }

    /** {@inheritDoc} */
    @Override
    public Observable<PaymentResponseDto> findByCreditId(final String creditId) {
        return RxJava3Adapter.fluxToObservable(
            creditPaymentRepository.findByCreditIdOrderByPaymentDateDesc(creditId)
                .map(this::toDto));
    }

    /**
     * Maps CreditPayment to DTO.
     * @param p payment entity
     * @return DTO
     */
    private PaymentResponseDto toDto(final CreditPayment p) {
        return PaymentResponseDto.builder()
            .id(p.getId()).creditId(p.getCreditId())
            .amount(p.getAmount()).remainingBalanceAfter(p.getRemainingBalanceAfter())
            .description(p.getDescription()).paymentDate(p.getPaymentDate())
            .build();
    }
}
