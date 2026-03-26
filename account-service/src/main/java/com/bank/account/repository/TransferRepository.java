package com.bank.account.repository;

import com.bank.account.model.Transfer;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Flux;

/** Reactive repository for Transfer entities. */
public interface TransferRepository extends ReactiveMongoRepository<Transfer, String> {

    /** Finds transfers by source account. */
    Flux<Transfer> findBySourceAccountId(String sourceAccountId);

    /** Finds transfers by destination account. */
    Flux<Transfer> findByDestinationAccountId(String destinationAccountId);
}
