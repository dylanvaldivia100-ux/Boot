package com.bank.creditcard.service;

import com.bank.creditcard.dto.CreditCardRequestDto;
import com.bank.creditcard.dto.CreditCardResponseDto;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;

/** Service interface for credit card CRUD operations. */
public interface CreditCardService {

    /** Returns all credit cards. */
    Observable<CreditCardResponseDto> findAll();

    /** Finds card by ID. */
    Single<CreditCardResponseDto> findById(String id);

    /** Finds cards by customer. */
    Observable<CreditCardResponseDto> findByCustomerId(String customerId);

    /** Creates new credit card. */
    Single<CreditCardResponseDto> create(CreditCardRequestDto requestDto);

    /** Updates credit card. */
    Single<CreditCardResponseDto> update(String id, CreditCardRequestDto requestDto);

    /** Deletes credit card. */
    Completable delete(String id);
}
