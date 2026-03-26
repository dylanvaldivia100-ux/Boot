package com.bank.credit.repository;

import com.bank.credit.model.CreditPayment;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Flux;

/** Reactive repository for CreditPayment entities. */
public interface CreditPaymentRepository extends ReactiveMongoRepository<CreditPayment, String> {

    /** Finds payments by credit ordered by date descending. */
    Flux<CreditPayment> findByCreditIdOrderByPaymentDateDesc(String creditId);

    /** Finds all payments by credit. */
    Flux<CreditPayment> findByCreditId(String creditId);
}
