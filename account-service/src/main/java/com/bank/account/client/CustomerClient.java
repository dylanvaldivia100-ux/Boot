package com.bank.account.client;

import com.bank.account.model.CustomerProfile;
import com.bank.account.model.CustomerType;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import java.util.Map;

/** WebClient for inter-service calls to Customer Service with Resilience4j circuit breaker. */
@Component
@Slf4j
public class CustomerClient {

    /** WebClient instance configured with base URL. */
    private final WebClient webClient;

    /**
     * Constructs CustomerClient with injected URL.
     * @param url customer-service base URL
     */
    public CustomerClient(@Value("${services.customer.url}") final String url) {
        this.webClient = WebClient.builder().baseUrl(url).build();
    }

    /**
     * Retrieves CustomerType for the given customer ID.
     * @param customerId the customer identifier
     * @return Mono of CustomerType
     */
    @CircuitBreaker(name = "customerClient", fallbackMethod = "customerTypeFallback")
    @SuppressWarnings("unchecked")
    public Mono<CustomerType> getCustomerType(final String customerId) {
        log.info("Fetching customer type for id={}", customerId);
        return webClient.get()
            .uri("/api/v1/customers/{id}", customerId)
            .retrieve()
            .bodyToMono(Map.class)
            .map(r -> CustomerType.valueOf((String) r.get("customerType")));
    }

    /**
     * Retrieves CustomerProfile for the given customer ID.
     * @param customerId the customer identifier
     * @return Mono of CustomerProfile
     */
    @CircuitBreaker(name = "customerClient", fallbackMethod = "customerProfileFallback")
    @SuppressWarnings("unchecked")
    public Mono<CustomerProfile> getCustomerProfile(final String customerId) {
        log.info("Fetching customer profile for id={}", customerId);
        return webClient.get()
            .uri("/api/v1/customers/{id}", customerId)
            .retrieve()
            .bodyToMono(Map.class)
            .map(r -> {
                String profile = (String) r.get("customerProfile");
                return profile != null ? CustomerProfile.valueOf(profile) : CustomerProfile.STANDARD;
            });
    }

    /**
     * Fallback for getCustomerType when circuit is open.
     * @param customerId the customer ID
     * @param ex the exception
     * @return PERSONAL as safe default
     */
    public Mono<CustomerType> customerTypeFallback(final String customerId, final Throwable ex) {
        log.warn("CustomerClient circuit open for id={}: {}", customerId, ex.getMessage());
        return Mono.error(new RuntimeException("Customer service unavailable"));
    }

    /**
     * Fallback for getCustomerProfile when circuit is open.
     * @param customerId the customer ID
     * @param ex the exception
     * @return STANDARD as safe default
     */
    public Mono<CustomerProfile> customerProfileFallback(
            final String customerId, final Throwable ex) {
        log.warn("CustomerClient profile circuit open for id={}: {}", customerId, ex.getMessage());
        return Mono.just(CustomerProfile.STANDARD);
    }
}
