package com.bank.creditcard.repository;

import com.bank.creditcard.model.CreditCard;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/** Reactive repository for CreditCard entities. */
public interface CreditCardRepository extends ReactiveMongoRepository<CreditCard, String> {

    /** Finds card by number. */
    Mono<CreditCard> findByCardNumber(String cardNumber);

    /** Finds cards by customer. */
    Flux<CreditCard> findByCustomerId(String customerId);

    /** Checks if card number exists. */
    Mono<Boolean> existsByCardNumber(String cardNumber);
}
