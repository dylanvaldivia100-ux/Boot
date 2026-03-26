package com.bank.creditcard.repository;

import com.bank.creditcard.model.CreditCardTransaction;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Flux;

/** Reactive repository for CreditCardTransaction entities. */
public interface CreditCardTransactionRepository
        extends ReactiveMongoRepository<CreditCardTransaction, String> {

    /** Finds transactions by card ordered by date descending. */
    Flux<CreditCardTransaction> findByCreditCardIdOrderByTransactionDateDesc(String creditCardId);

    /** Finds top 10 transactions by card ordered by date descending. */
    Flux<CreditCardTransaction> findTop10ByCreditCardIdOrderByTransactionDateDesc(String id);
}
