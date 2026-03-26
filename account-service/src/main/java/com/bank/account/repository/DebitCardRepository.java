package com.bank.account.repository;

import com.bank.account.model.DebitCard;
import com.bank.account.model.DebitCardStatus;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Reactive repository for DebitCard entities.
 */
@Repository
public interface DebitCardRepository extends ReactiveMongoRepository<DebitCard, String> {

    /**
     * Finds all debit cards belonging to a customer.
     * @param customerId customer identifier
     * @return Flux of debit cards
     */
    Flux<DebitCard> findByCustomerId(String customerId);

    /**
     * Finds all debit cards linked to a specific bank account.
     * @param accountId bank account identifier
     * @return Flux of debit cards
     */
    Flux<DebitCard> findByAccountId(String accountId);

    /**
     * Finds a debit card by its card number. Used during payment validation.
     * @param cardNumber the 16-character card number
     * @return Mono with the card or empty if not found
     */
    Mono<DebitCard> findByCardNumber(String cardNumber);

    /**
     * Checks whether an account already has a debit card with the given status.
     * Enforces the one-active-card-per-account rule.
     * @param accountId bank account identifier
     * @param status    status to check (typically ACTIVE)
     * @return Mono true if such a card exists
     */
    Mono<Boolean> existsByAccountIdAndStatus(String accountId, DebitCardStatus status);
}