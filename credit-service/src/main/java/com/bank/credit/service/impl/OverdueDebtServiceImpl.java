package com.bank.credit.service.impl;

import com.bank.credit.repository.CreditRepository;
import com.bank.credit.service.OverdueDebtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;

/**
 * Implementation of OverdueDebtService.
 * Caches overdue debt status in Redis (TTL 1 hour) to reduce MongoDB queries.
 * Cache key format: credit:overdue:{customerId} → "true" | "false"
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class OverdueDebtServiceImpl implements OverdueDebtService {

    /** Redis key prefix for overdue debt cache entries. */
    private static final String OVERDUE_KEY_PREFIX = "credit:overdue:";

    /** TTL for cached overdue status. */
    private static final Duration CACHE_TTL = Duration.ofHours(1);

    /** Credit repository for MongoDB queries. */
    private final CreditRepository creditRepository;

    /** Reactive Redis template for cache operations. */
    private final ReactiveStringRedisTemplate redisTemplate;

    /** {@inheritDoc} */
    @Override
    public Mono<Boolean> hasOverdueDebt(final String customerId) {
        String key = OVERDUE_KEY_PREFIX + customerId;
        return redisTemplate.hasKey(key)
                .flatMap(cached -> {
                    if (Boolean.TRUE.equals(cached)) {
                        log.debug("Overdue cache HIT for customerId={}", customerId);
                        return redisTemplate.opsForValue()
                                .get(key)
                                .map("true"::equals);
                    }
                    log.debug("Overdue cache MISS for customerId={}, querying MongoDB", customerId);
                    return computeAndCache(customerId);
                });
    }

    /** {@inheritDoc} */
    @Override
    public Mono<Void> refreshCache(final String customerId) {
        String key = OVERDUE_KEY_PREFIX + customerId;
        return redisTemplate.delete(key)
                .then(computeAndCache(customerId))
                .then();
    }

    /**
     * Queries MongoDB for overdue debts and stores the result in Redis.
     * A credit is overdue when: status=ACTIVE, endDate before today,
     * and remainingBalance greater than zero.
     * @param customerId customer identifier
     * @return Mono of boolean result (true = has overdue debt)
     */
    private Mono<Boolean> computeAndCache(final String customerId) {
        return creditRepository
                .existsByCustomerIdAndStatusAndEndDateBeforeAndRemainingBalanceGreaterThan(
                        customerId, "ACTIVE", LocalDate.now(), BigDecimal.ZERO)
                .flatMap(hasOverdue -> {
                    String key = OVERDUE_KEY_PREFIX + customerId;
                    String value = Boolean.TRUE.equals(hasOverdue) ? "true" : "false";
                    return redisTemplate.opsForValue()
                            .set(key, value, CACHE_TTL)
                            .doOnSuccess(ok -> log.debug(
                                    "Cached overdue={} for customerId={} TTL={}",
                                    value, customerId, CACHE_TTL))
                            .thenReturn(hasOverdue);
                });
    }
}