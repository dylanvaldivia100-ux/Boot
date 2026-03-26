package com.bank.credit.service;

import reactor.core.publisher.Mono;

/**
 * Service contract for overdue debt verification.
 * Uses Redis as a cache layer backed by MongoDB for persistence.
 */
public interface OverdueDebtService {

    /**
     * Determines whether a customer has any overdue credit debt.
     * Checks Redis cache first; falls back to MongoDB if not cached.
     * @param customerId customer identifier
     * @return Mono true if the customer has at least one overdue credit
     */
    Mono<Boolean> hasOverdueDebt(String customerId);

    /**
     * Invalidates and rebuilds the overdue cache entry for a customer.
     * Should be called after any credit or payment change.
     * @param customerId customer identifier
     * @return Mono signalling completion
     */
    Mono<Void> refreshCache(String customerId);
}