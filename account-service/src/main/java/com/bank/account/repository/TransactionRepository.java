package com.bank.account.repository;

import com.bank.account.model.Transaction;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Flux;
import java.time.LocalDateTime;

/** Reactive repository for Transaction entities. */
public interface TransactionRepository extends ReactiveMongoRepository<Transaction, String> {

    /** Finds transactions for an account ordered by date descending. */
    Flux<Transaction> findByAccountIdOrderByTransactionDateDesc(String accountId);

    /** Finds transactions for an account. */
    Flux<Transaction> findByAccountId(String accountId);

    /** Finds top 10 transactions for an account ordered by date descending. */
    Flux<Transaction> findTop10ByAccountIdOrderByTransactionDateDesc(String accountId);

    /** Finds transactions between dates. */
    Flux<Transaction> findByAccountIdAndTransactionDateBetween(
        String accountId, LocalDateTime start, LocalDateTime end);
}
