package com.bank.account.client;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

/**
 * WebClient for inter-service calls to Credit Service.
 * Used to verify overdue debt status before allowing product acquisition.
 */
@Component
@Slf4j
public class CreditClient {

    /** WebClient instance configured with credit-service base URL. */
    private final WebClient webClient;

    /**
     * Constructs CreditClient with the injected credit-service URL.
     * @param url credit-service base URL from config
     */
    public CreditClient(@Value("${services.credit.url}") final String url) {
        this.webClient = WebClient.builder().baseUrl(url).build();
    }

    /**
     * Checks whether a customer has any overdue debt in the credit service.
     * Result is cached in Redis on the credit-service side.
     * @param customerId customer identifier
     * @return Mono true if the customer has overdue debts
     */
    @CircuitBreaker(name = "creditClient", fallbackMethod = "hasOverdueDebtFallback")
    public Mono<Boolean> hasOverdueDebt(final String customerId) {
        log.info("Checking overdue debt for customerId={}", customerId);
        return webClient.get()
                .uri("/api/v1/credits/customer/{id}/overdue", customerId)
                .retrieve()
                .bodyToMono(Boolean.class);
    }

    /**
     * Fallback when credit-service is unavailable.
     * Denies product acquisition to protect against unverified debt status.
     * @param customerId customer ID
     * @param ex the exception that triggered the fallback
     * @return Mono error indicating the service is unavailable
     */
    public Mono<Boolean> hasOverdueDebtFallback(
            final String customerId, final Throwable ex) {
        log.warn("CreditClient circuit open for customerId={}: {}", customerId, ex.getMessage());
        return Mono.error(new RuntimeException(
                "Credit service unavailable, cannot verify debt status"));
    }
}