package com.bank.gateway;

import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import reactor.core.publisher.Mono;

/**
 * Configuration for Redis-based rate limiting in the API Gateway.
 * Defines how requests are grouped for rate limit counting.
 */
@Configuration
public class RateLimiterConfig {

    /**
     * Resolves the rate limit key based on the client IP address.
     * Each unique IP will have its own request counter in Redis.
     * @return KeyResolver that uses the remote address as key
     */
    @Bean
    public KeyResolver ipKeyResolver() {
        return exchange -> Mono.justOrEmpty(
                        exchange.getRequest().getRemoteAddress()
                )
                .map(addr -> addr.getAddress().getHostAddress())
                .defaultIfEmpty("unknown");
    }
}