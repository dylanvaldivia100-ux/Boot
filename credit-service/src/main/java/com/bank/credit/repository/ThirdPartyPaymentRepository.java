package com.bank.credit.repository;

import com.bank.credit.model.ThirdPartyPayment;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;

/**
 * Reactive repository for ThirdPartyPayment entities.
 */
@Repository
public interface ThirdPartyPaymentRepository
        extends ReactiveMongoRepository<ThirdPartyPayment, String> {

    /**
     * Finds all payments made by a specific payer, newest first.
     * @param payerId payer customer identifier
     * @return Flux of payments made by that customer
     */
    Flux<ThirdPartyPayment> findByPayerIdOrderByPaymentDateDesc(String payerId);

    /**
     * Finds all third-party payments applied to a specific credit, newest first.
     * @param creditId credit identifier
     * @return Flux of third-party payments received by that credit
     */
    Flux<ThirdPartyPayment> findByCreditIdOrderByPaymentDateDesc(String creditId);
}