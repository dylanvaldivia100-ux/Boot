package com.bank.credit.controller;

import com.bank.credit.service.OverdueDebtService;
import io.reactivex.rxjava3.core.Single;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.adapter.rxjava.RxJava3Adapter;

/**
 * Reactive controller for overdue debt verification.
 * Consumed internally by account-service and credit-card-service
 * before allowing a customer to acquire a new product.
 */
@RestController
@RequestMapping("/api/v1/credits")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Credits", description = "Bank credit management")
public class OverdueDebtController {

    /** Overdue debt verification service. */
    private final OverdueDebtService overdueDebtService;

    /**
     * Checks whether a customer has any overdue credit debt.
     * Returns true if the customer is blocked from acquiring new products.
     * @param customerId customer identifier
     * @return Single boolean — true if overdue debt exists
     */
    @GetMapping("/customer/{customerId}/overdue")
    @Operation(summary = "Check if customer has overdue debt on any credit product")
    public Single<Boolean> hasOverdueDebt(@PathVariable final String customerId) {
        log.debug("GET /api/v1/credits/customer/{}/overdue", customerId);
        return RxJava3Adapter.monoToSingle(overdueDebtService.hasOverdueDebt(customerId));
    }
}