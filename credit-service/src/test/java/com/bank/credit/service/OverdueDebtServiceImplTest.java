package com.bank.credit.service;

import com.bank.credit.repository.CreditRepository;
import com.bank.credit.service.impl.OverdueDebtServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.data.redis.core.ReactiveValueOperations;
import reactor.core.publisher.Mono;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for OverdueDebtServiceImpl.
 * Covers Redis cache hit/miss scenarios and MongoDB fallback.
 */
@ExtendWith(MockitoExtension.class)
class OverdueDebtServiceImplTest {

    @Mock
    private CreditRepository creditRepository;

    @Mock
    private ReactiveStringRedisTemplate redisTemplate;

    @InjectMocks
    private OverdueDebtServiceImpl overdueDebtService;

    // ─── hasOverdueDebt ───────────────────────────────────────────────────

    @Test
    @DisplayName("hasOverdueDebt: returns true when Redis cache says true")
    void hasOverdueDebt_cacheHitTrue() {
        ReactiveValueOperations<String, String> valueOps = mock(ReactiveValueOperations.class);
        when(redisTemplate.hasKey(anyString())).thenReturn(Mono.just(true));
        when(redisTemplate.opsForValue()).thenReturn(valueOps);
        when(valueOps.get(anyString())).thenReturn(Mono.just("true"));

        Boolean result = overdueDebtService.hasOverdueDebt("cust-001").block();

        assertTrue(result);
    }

    @Test
    @DisplayName("hasOverdueDebt: returns false when Redis cache says false")
    void hasOverdueDebt_cacheHitFalse() {
        ReactiveValueOperations<String, String> valueOps = mock(ReactiveValueOperations.class);
        when(redisTemplate.hasKey(anyString())).thenReturn(Mono.just(true));
        when(redisTemplate.opsForValue()).thenReturn(valueOps);
        when(valueOps.get(anyString())).thenReturn(Mono.just("false"));

        Boolean result = overdueDebtService.hasOverdueDebt("cust-001").block();

        assertFalse(result);
    }

    @Test
    @DisplayName("hasOverdueDebt: queries MongoDB on cache miss and returns true")
    void hasOverdueDebt_cacheMiss_mongoTrue() {
        ReactiveValueOperations<String, String> valueOps = mock(ReactiveValueOperations.class);
        when(redisTemplate.hasKey(anyString())).thenReturn(Mono.just(false));
        when(creditRepository
                .existsByCustomerIdAndStatusAndEndDateBeforeAndRemainingBalanceGreaterThan(
                        anyString(), anyString(), any(), any()))
                .thenReturn(Mono.just(true));
        when(redisTemplate.opsForValue()).thenReturn(valueOps);
        when(valueOps.set(anyString(), anyString(), any())).thenReturn(Mono.just(true));

        Boolean result = overdueDebtService.hasOverdueDebt("cust-001").block();

        assertTrue(result);
        verify(creditRepository)
                .existsByCustomerIdAndStatusAndEndDateBeforeAndRemainingBalanceGreaterThan(
                        anyString(), anyString(), any(), any());
    }

    @Test
    @DisplayName("hasOverdueDebt: queries MongoDB on cache miss and returns false")
    void hasOverdueDebt_cacheMiss_mongoFalse() {
        ReactiveValueOperations<String, String> valueOps = mock(ReactiveValueOperations.class);
        when(redisTemplate.hasKey(anyString())).thenReturn(Mono.just(false));
        when(creditRepository
                .existsByCustomerIdAndStatusAndEndDateBeforeAndRemainingBalanceGreaterThan(
                        anyString(), anyString(), any(), any()))
                .thenReturn(Mono.just(false));
        when(redisTemplate.opsForValue()).thenReturn(valueOps);
        when(valueOps.set(anyString(), anyString(), any())).thenReturn(Mono.just(true));

        Boolean result = overdueDebtService.hasOverdueDebt("cust-001").block();

        assertFalse(result);
    }

    // ─── refreshCache ─────────────────────────────────────────────────────

    @Test
    @DisplayName("refreshCache: deletes key and recomputes from MongoDB")
    void refreshCache_deletesAndRecomputes() {
        ReactiveValueOperations<String, String> valueOps = mock(ReactiveValueOperations.class);
        when(redisTemplate.delete(anyString())).thenReturn(Mono.just(1L));
        when(creditRepository
                .existsByCustomerIdAndStatusAndEndDateBeforeAndRemainingBalanceGreaterThan(
                        anyString(), anyString(), any(), any()))
                .thenReturn(Mono.just(false));
        when(redisTemplate.opsForValue()).thenReturn(valueOps);
        when(valueOps.set(anyString(), anyString(), any())).thenReturn(Mono.just(true));

        overdueDebtService.refreshCache("cust-001").block();

        verify(redisTemplate).delete(anyString());
        verify(creditRepository)
                .existsByCustomerIdAndStatusAndEndDateBeforeAndRemainingBalanceGreaterThan(
                        anyString(), anyString(), any(), any());
    }
}