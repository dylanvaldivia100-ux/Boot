package com.bank.yanki.repository;

import com.bank.yanki.model.Wallet;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

/**
 * Reactive MongoDB repository for Yanki wallets.
 */
@Repository
public interface WalletRepository extends ReactiveMongoRepository<Wallet, String> {

    /**
     * Finds a wallet by phone number — the primary payment address.
     * Used in every payment lookup; results are cached in Redis.
     *
     * @param phoneNumber mobile phone number
     * @return Mono with the wallet or empty if not found
     */
    Mono<Wallet> findByPhoneNumber(String phoneNumber);

    /**
     * Finds a wallet by document number.
     *
     * @param documentNumber identification document number
     * @return Mono with the wallet or empty
     */
    Mono<Wallet> findByDocumentNumber(String documentNumber);

    /**
     * Checks whether a phone number is already registered.
     *
     * @param phoneNumber phone number to check
     * @return Mono true if a wallet exists with that phone number
     */
    Mono<Boolean> existsByPhoneNumber(String phoneNumber);

    /**
     * Checks whether a document number is already registered.
     *
     * @param documentNumber document number to check
     * @return Mono true if a wallet exists with that document number
     */
    Mono<Boolean> existsByDocumentNumber(String documentNumber);

    /**
     * Checks whether an IMEI is already registered.
     * Enforces one wallet per physical device.
     *
     * @param imei device IMEI
     * @return Mono true if a wallet exists with that IMEI
     */
    Mono<Boolean> existsByImei(String imei);
}
