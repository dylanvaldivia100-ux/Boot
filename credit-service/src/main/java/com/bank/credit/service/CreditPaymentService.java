package com.bank.credit.service;

import com.bank.credit.dto.PaymentRequestDto;
import com.bank.credit.dto.PaymentResponseDto;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;

/** Service interface for credit payment operations. */
public interface CreditPaymentService {

    /** Processes a payment on a credit. */
    Single<PaymentResponseDto> makePayment(PaymentRequestDto requestDto);

    /** Returns payment history for a credit. */
    Observable<PaymentResponseDto> findByCreditId(String creditId);
}
