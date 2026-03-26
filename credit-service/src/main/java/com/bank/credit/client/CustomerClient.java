package com.bank.credit.client;

import com.bank.credit.model.CustomerType;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.Map;

/** WebClient for Customer Service with circuit breaker. */
@Component
@Slf4j
public class CustomerClient {

    /** WebClient instance. */
    private final WebClient webClient;

    /**
     * Constructor.
     * @param url customer-service URL
     */
    public CustomerClient(@Value("${services.customer.url}") final String url) {
        this.webClient = WebClient.builder().baseUrl(url).build();
    }

    /**
     * Retrieves customer type for the given ID.
     * @param customerId customer identifier
     * @return Mono of CustomerType
     */
    @CircuitBreaker(name = "customerClient", fallbackMethod = "fallback")
    @SuppressWarnings("unchecked")
    public Mono<CustomerType> getCustomerType(final String customerId) {
        return webClient.get()
                .uri("/api/v1/customers/{id}", customerId)
                .retrieve()
                .bodyToMono(Map.class)
                .map(r -> CustomerType.valueOf((String) r.get("customerType")));
    }

    /**
     * Verifies that a customer exists and is ACTIVE.
     * Used to validate the payer identity in third-party payments.
     * @param customerId customer identifier to verify
     * @return Mono true if customer exists and is active, error otherwise
     */
    @CircuitBreaker(name = "customerClient", fallbackMethod = "verifyFallback")
    @SuppressWarnings("unchecked")
    public Mono<Boolean> verifyCustomerExists(final String customerId) {
        log.info("Verifying customer exists id={}", customerId);
        return webClient.get()
                .uri("/api/v1/customers/{id}", customerId)
                .retrieve()
                .onStatus(HttpStatus.NOT_FOUND::equals,
                        response -> Mono.error(
                                new RuntimeException("Payer customer not found: " + customerId)))
                .bodyToMono(Map.class)
                .map(r -> "ACTIVE".equals(r.get("status")));
    }

    /**
     * Fallback for getCustomerType.
     * @param customerId customer ID
     * @param ex the exception
     * @return Mono error
     */
    public Mono<CustomerType> fallback(final String customerId, final Throwable ex) {
        log.warn("CustomerClient circuit open for id={}: {}", customerId, ex.getMessage());
        return Mono.error(new RuntimeException("Customer service unavailable"));
    }

    /**
     * Fallback for verifyCustomerExists.
     * @param customerId customer ID
     * @param ex the exception
     * @return Mono error
     */
    public Mono<Boolean> verifyFallback(final String customerId, final Throwable ex) {
        log.warn("CustomerClient verify circuit open for id={}: {}", customerId, ex.getMessage());
        return Mono.error(new RuntimeException("Customer service unavailable"));
    }
}