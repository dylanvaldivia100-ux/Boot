package com.bank.account.repository;

import com.bank.account.model.AccountType;
import com.bank.account.model.BankAccount;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/** Reactive repository for BankAccount entities. */
public interface BankAccountRepository extends ReactiveMongoRepository<BankAccount, String> {

    /** Finds account by account number. */
    Mono<BankAccount> findByAccountNumber(String accountNumber);

    /** Finds all accounts for a customer. */
    Flux<BankAccount> findByCustomerId(String customerId);

    /** Finds accounts by customer and type. */
    Flux<BankAccount> findByCustomerIdAndAccountType(String customerId, AccountType accountType);

    /** Counts accounts by customer and type. */
    Mono<Long> countByCustomerIdAndAccountType(String customerId, AccountType accountType);

    /** Checks if account number exists. */
    Mono<Boolean> existsByAccountNumber(String accountNumber);
}
