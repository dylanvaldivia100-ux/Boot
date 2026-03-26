package com.bank.account.service;

import com.bank.account.dto.DebitCardPaymentRequestDto;
import com.bank.account.dto.DebitCardPaymentResponseDto;
import com.bank.account.dto.DebitCardRequestDto;
import com.bank.account.dto.DebitCardResponseDto;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;

/**
 * Service contract for debit card issuance and payment operations.
 */
public interface DebitCardService {

    /**
     * Issues a new debit card linked to the specified bank account.
     * Validates: account is ACTIVE, customer has no overdue debt,
     * and the account has no existing ACTIVE debit card.
     * Publishes DEBIT_CARD_ISSUED event to Kafka.
     * @param request contains accountId and customerId
     * @return Single with the issued card details
     */
    Single<DebitCardResponseDto> issueCard(DebitCardRequestDto request);

    /**
     * Processes a payment using a debit card.
     * Applies the same withdrawal rules (commissions, movement limits)
     * as a standard account withdrawal.
     * Publishes DEBIT_CARD_PAYMENT event to Kafka.
     * @param request contains cardNumber, amount and description
     * @return Single with payment details including balance after debit
     */
    Single<DebitCardPaymentResponseDto> pay(DebitCardPaymentRequestDto request);

    /**
     * Returns all debit cards owned by a customer.
     * Results are served from Redis cache when available.
     * @param customerId customer identifier
     * @return Observable stream of debit card records
     */
    Observable<DebitCardResponseDto> findByCustomerId(String customerId);

    /**
     * Returns all debit cards linked to a specific bank account.
     * @param accountId bank account identifier
     * @return Observable stream of debit card records
     */
    Observable<DebitCardResponseDto> findByAccountId(String accountId);
}