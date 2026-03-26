package com.bank.yanki.service;

import com.bank.yanki.dto.PaymentRequestDto;
import com.bank.yanki.dto.PaymentResponseDto;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;

/** Contract for Yanki wallet payment operations. */
public interface PaymentService {

    /**
     * Initiates a payment between two Yanki wallets identified by phone number.
     *
     * <p>Behaviour by debit card configuration:
     * <ul>
     *   <li>Neither wallet linked → synchronous internal balance transfer,
     *       returns COMPLETED.</li>
     *   <li>Sender linked → publishes DEBIT event to account-service,
     *       returns PENDING.</li>
     *   <li>Receiver linked → updates sender internal balance, publishes
     *       CREDIT event, returns PENDING.</li>
     *   <li>Both linked → publishes DEBIT event; CREDIT is chained after
     *       the DEBIT response arrives via Kafka.</li>
     * </ul>
     *
     * @param request payment details
     * @return Single with the payment record
     */
    Single<PaymentResponseDto> sendPayment(PaymentRequestDto request);

    /**
     * Returns all payments sent from a phone number.
     *
     * @param phoneNumber sender's phone number
     * @return Observable stream of payments
     */
    Observable<PaymentResponseDto> findSentPayments(String phoneNumber);

    /**
     * Returns all payments received by a phone number.
     *
     * @param phoneNumber receiver's phone number
     * @return Observable stream of payments
     */
    Observable<PaymentResponseDto> findReceivedPayments(String phoneNumber);

    /**
     * Applies the result of a bank operation response from account-service.
     * Called by {@link YankiEventConsumer} when a DEBIT or CREDIT bank
     * operation response arrives via Kafka.
     *
     * @param paymentId     payment record to update
     * @param operationType DEBIT or CREDIT
     * @param success       whether the bank operation succeeded
     * @param errorMessage  error detail on failure
     */
    void applyBankOperationResult(String paymentId, String operationType,
                                  boolean success, String errorMessage);
}
