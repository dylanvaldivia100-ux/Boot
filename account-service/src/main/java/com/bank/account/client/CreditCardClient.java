package com.bank.account.client;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import java.util.List;
import java.util.Map;

/** WebClient for inter-service calls to Credit Card Service. */
@Component
@Slf4j
public class CreditCardClient {

    /** WebClient instance. */
    private final WebClient webClient;

    /**
     * Constructs CreditCardClient with injected URL.
     * @param url credit-card-service base URL
     */
    public CreditCardClient(@Value("${services.credit-card.url}") final String url) {
        this.webClient = WebClient.builder().baseUrl(url).build();
    }

    /**
     * Checks if a customer has at least one active credit card.
     * @param customerId the customer identifier
     * @return Mono of Boolean true if has credit card
     */
    @CircuitBreaker(name = "creditCardClient", fallbackMethod = "hasCreditCardFallback")
    @SuppressWarnings("unchecked")
    public Mono<Boolean> customerHasCreditCard(final String customerId) {
        log.info("Checking credit cards for customerId={}", customerId);
        return webClient.get()
            .uri("/api/v1/credit-cards/customer/{id}", customerId)
            .retrieve()
            .bodyToFlux(Map.class)
            .filter(card -> "ACTIVE".equals(card.get("status")))
            .hasElements();
    }

    /**
     * Fallback when credit-card-service is unavailable.
     * @param customerId customer ID
     * @param ex the exception
     * @return Mono error indicating service unavailable
     */
    public Mono<Boolean> hasCreditCardFallback(final String customerId, final Throwable ex) {
        log.warn("CreditCardClient circuit open for id={}: {}", customerId, ex.getMessage());
        return Mono.error(new RuntimeException("Credit card service unavailable"));
    }
}
