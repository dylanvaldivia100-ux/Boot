package com.bank.credit.service;

import com.bank.credit.dto.ThirdPartyPaymentRequestDto;
import com.bank.credit.dto.ThirdPartyPaymentResponseDto;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;

/**
 * Service contract for third-party credit payment operations.
 * Any customer can pay towards a credit product that belongs to another customer.
 */
public interface ThirdPartyPaymentService {

    /**
     * Processes a payment on a credit product owned by a different customer.
     * Validates payer existence, credit eligibility, and payment amount.
     * Refreshes the overdue debt cache for the credit owner after payment.
     * Publishes a THIRD_PARTY_CREDIT_PAYMENT event to Kafka.
     * @param request payment details including payerId, creditId and amount
     * @return Single with the persisted payment record
     */
    Single<ThirdPartyPaymentResponseDto> makeThirdPartyPayment(
            ThirdPartyPaymentRequestDto request);

    /**
     * Returns all third-party payments made by a specific payer.
     * @param payerId payer customer identifier
     * @return Observable stream of payment records
     */
    Observable<ThirdPartyPaymentResponseDto> findByPayerId(String payerId);

    /**
     * Returns all third-party payments received by a specific credit.
     * @param creditId credit identifier
     * @return Observable stream of payment records
     */
    Observable<ThirdPartyPaymentResponseDto> findByCreditId(String creditId);
}