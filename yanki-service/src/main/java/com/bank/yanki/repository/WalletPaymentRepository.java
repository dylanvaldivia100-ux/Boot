package com.bank.yanki.repository;

import com.bank.yanki.model.WalletPayment;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;

/**
 * Reactive MongoDB repository for Yanki payment records.
 */
@Repository
public interface WalletPaymentRepository extends ReactiveMongoRepository<WalletPayment, String> {

    /**
     * Returns all payments sent from a phone number, ordered by creation date descending.
     *
     * @param senderPhone sender's phone number
     * @return Flux of payment records
     */
    Flux<WalletPayment> findBySenderPhoneOrderByCreatedAtDesc(String senderPhone);

    /**
     * Returns all payments received by a phone number, ordered by creation date descending.
     *
     * @param receiverPhone receiver's phone number
     * @return Flux of payment records
     */
    Flux<WalletPayment> findByReceiverPhoneOrderByCreatedAtDesc(String receiverPhone);
}
