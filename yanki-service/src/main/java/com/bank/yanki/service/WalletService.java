package com.bank.yanki.service;

import com.bank.yanki.dto.LinkDebitCardRequestDto;
import com.bank.yanki.dto.WalletRequestDto;
import com.bank.yanki.dto.WalletResponseDto;
import io.reactivex.rxjava3.core.Single;

/** Contract for Yanki wallet lifecycle operations. */
public interface WalletService {

    /**
     * Creates a new Yanki wallet.
     * Validates uniqueness of phone number, document number and IMEI.
     *
     * @param request wallet creation data
     * @return Single with the created wallet
     */
    Single<WalletResponseDto> create(WalletRequestDto request);

    /**
     * Finds a wallet by its identifier.
     *
     * @param id wallet identifier
     * @return Single with the wallet
     */
    Single<WalletResponseDto> findById(String id);

    /**
     * Finds a wallet by its phone number.
     * Result is cached in Redis for fast payment lookups.
     *
     * @param phoneNumber mobile phone number
     * @return Single with the wallet
     */
    Single<WalletResponseDto> findByPhoneNumber(String phoneNumber);

    /**
     * Initiates the async debit card linking flow.
     * Sets wallet status to LINKING_CARD and publishes a
     * {@code YankiDebitCardLinkRequestEvent} to Kafka.
     * The wallet is updated asynchronously when account-service responds.
     *
     * @param walletId wallet identifier
     * @param request  debit card number to link
     * @return Single with the updated wallet (status = LINKING_CARD)
     */
    Single<WalletResponseDto> linkDebitCard(String walletId, LinkDebitCardRequestDto request);

    /**
     * Applies the result of a debit card link response from account-service.
     * Called by {@link YankiEventConsumer} upon receiving the Kafka response.
     *
     * @param walletId    wallet to update
     * @param accountId   bank account id resolved by account-service (null on failure)
     * @param cardNumber  debit card number
     * @param success     whether the link succeeded
     * @param errorMessage error detail when success is false
     */
    void applyDebitCardLinkResult(String walletId, String accountId,
                                  String cardNumber, boolean success,
                                  String errorMessage);
}
