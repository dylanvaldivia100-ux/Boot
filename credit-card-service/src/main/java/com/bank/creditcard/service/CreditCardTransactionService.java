package com.bank.creditcard.service;

import com.bank.creditcard.dto.CreditCardTransactionRequestDto;
import com.bank.creditcard.dto.CreditCardTransactionResponseDto;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;

/** Service interface for credit card transaction operations. */
public interface CreditCardTransactionService {

    /** Processes a consumption. */
    Single<CreditCardTransactionResponseDto> consume(CreditCardTransactionRequestDto requestDto);

    /** Processes a payment. */
    Single<CreditCardTransactionResponseDto> pay(CreditCardTransactionRequestDto requestDto);

    /** Returns transaction history for a card. */
    Observable<CreditCardTransactionResponseDto> findByCreditCardId(String creditCardId);

    /** Returns last 10 transactions for a card. */
    Observable<CreditCardTransactionResponseDto> findLast10ByCreditCardId(String creditCardId);
}
