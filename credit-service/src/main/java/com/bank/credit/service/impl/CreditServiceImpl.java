package com.bank.credit.service.impl;

import com.bank.credit.client.CustomerClient;
import com.bank.credit.dto.CreditRequestDto;
import com.bank.credit.dto.CreditResponseDto;
import com.bank.credit.exception.BusinessRuleException;
import com.bank.credit.exception.CreditNotFoundException;
import com.bank.credit.model.*;
import com.bank.credit.repository.CreditRepository;
import com.bank.credit.service.CreditService;
import com.bank.credit.service.OverdueDebtService;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.adapter.rxjava.RxJava3Adapter;
import reactor.core.publisher.Mono;
import java.time.LocalDateTime;

/** Credit service implementation with business rule validation using RxJava3. */
@Service
@RequiredArgsConstructor
@Slf4j
public class CreditServiceImpl implements CreditService {

    /** Credit repository. */
    private final CreditRepository creditRepository;

    /** Customer service client. */
    private final CustomerClient customerClient;

    private final OverdueDebtService overdueDebtService;
    /** {@inheritDoc} */
    @Override
    public Observable<CreditResponseDto> findAll() {
        return RxJava3Adapter.fluxToObservable(creditRepository.findAll().map(this::toDto));
    }

    /** {@inheritDoc} */
    @Override
    public Single<CreditResponseDto> findById(final String id) {
        return RxJava3Adapter.monoToSingle(
            creditRepository.findById(id)
                .switchIfEmpty(Mono.error(new CreditNotFoundException("Credit not found: " + id)))
                .map(this::toDto));
    }

    /** {@inheritDoc} */
    @Override
    public Observable<CreditResponseDto> findByCustomerId(final String customerId) {
        return RxJava3Adapter.fluxToObservable(
            creditRepository.findByCustomerId(customerId).map(this::toDto));
    }

    /** {@inheritDoc} */
    @Override
    public Single<CreditResponseDto> create(final CreditRequestDto req) {
        log.info("Creating {} credit for customer={}", req.getCreditType(), req.getCustomerId());
        return RxJava3Adapter.monoToSingle(
                overdueDebtService.hasOverdueDebt(req.getCustomerId())
                        .flatMap(hasOverdue -> hasOverdue
                                ? Mono.error(new BusinessRuleException(
                                "Customer has overdue debts and cannot acquire new credit products"))
                                : customerClient.getCustomerType(req.getCustomerId()))
                        .flatMap(type -> validateRules(req, type))
                        .flatMap(type -> creditRepository.save(build(req, type)))
                        .doOnNext(saved -> overdueDebtService.refreshCache(saved.getCustomerId())
                                .subscribe(
                                        v -> { },
                                        err -> log.warn("Cache refresh failed for customer={}: {}",
                                                saved.getCustomerId(), err.getMessage())))
                        .map(this::toDto));
    }

    /** {@inheritDoc} */
    @Override
    public Single<CreditResponseDto> update(final String id, final CreditRequestDto req) {
        return RxJava3Adapter.monoToSingle(
            creditRepository.findById(id)
                .switchIfEmpty(Mono.error(new CreditNotFoundException("Credit not found: " + id)))
                .flatMap(c -> {
                    c.setInterestRate(req.getInterestRate());
                    c.setEndDate(req.getEndDate());
                    c.setUpdatedAt(LocalDateTime.now());
                    return creditRepository.save(c);
                })
                .map(this::toDto));
    }

    /** {@inheritDoc} */
    @Override
    public Completable delete(final String id) {
        return RxJava3Adapter.monoToCompletable(
            creditRepository.findById(id)
                .switchIfEmpty(Mono.error(new CreditNotFoundException("Credit not found: " + id)))
                .flatMap(c -> creditRepository.deleteById(id)));
    }

    /**
     * Validates credit rules per customer type.
     * PERSONAL: max one credit allowed.
     * @param req credit request
     * @param type customer type
     * @return Mono of CustomerType when valid
     */
    private Mono<CustomerType> validateRules(
            final CreditRequestDto req, final CustomerType type) {
        if (type == CustomerType.PERSONAL && req.getCreditType() == CreditType.PERSONAL) {
            return creditRepository.countByCustomerIdAndCreditType(
                    req.getCustomerId(), CreditType.PERSONAL)
                .flatMap(count -> count >= 1
                    ? Mono.error(new BusinessRuleException(
                        "Personal customers can only have one personal credit"))
                    : Mono.just(type));
        }
        return Mono.just(type);
    }

    /**
     * Builds Credit entity from request.
     * @param req request DTO
     * @param type customer type
     * @return Credit entity
     */
    private Credit build(final CreditRequestDto req, final CustomerType type) {
        return Credit.builder()
            .customerId(req.getCustomerId())
            .customerType(type)
            .creditType(req.getCreditType())
            .amount(req.getAmount())
            .remainingBalance(req.getAmount())
            .interestRate(req.getInterestRate())
            .status("ACTIVE")
            .startDate(req.getStartDate())
            .endDate(req.getEndDate())
            .createdAt(LocalDateTime.now())
            .updatedAt(LocalDateTime.now())
            .build();
    }

    /**
     * Maps Credit entity to DTO.
     * @param c credit entity
     * @return DTO
     */
    private CreditResponseDto toDto(final Credit c) {
        return CreditResponseDto.builder()
            .id(c.getId()).customerId(c.getCustomerId())
            .customerType(c.getCustomerType()).creditType(c.getCreditType())
            .amount(c.getAmount()).remainingBalance(c.getRemainingBalance())
            .interestRate(c.getInterestRate()).status(c.getStatus())
            .startDate(c.getStartDate()).endDate(c.getEndDate())
            .createdAt(c.getCreatedAt()).updatedAt(c.getUpdatedAt())
            .build();
    }
}
