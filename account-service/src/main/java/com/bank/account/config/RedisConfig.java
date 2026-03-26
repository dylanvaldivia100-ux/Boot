package com.bank.account.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.redis.connection.ReactiveRedisConnectionFactory;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;

/**
 * Redis configuration for the account service.
 * Provides a reactive template to cache debit card status
 * and accelerate payment validations.
 */
@Configuration
public class RedisConfig {

    /**
     * Reactive Redis string template using the auto-configured factory.
     * @param factory Spring Boot auto-configured Lettuce connection factory
     * @return ReactiveStringRedisTemplate instance
     */
    @Bean
    @Primary
    public ReactiveStringRedisTemplate reactiveStringRedisTemplate(
            final ReactiveRedisConnectionFactory factory) {
        return new ReactiveStringRedisTemplate(factory);
    }
}