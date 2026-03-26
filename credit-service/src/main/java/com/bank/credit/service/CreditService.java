package com.bank.credit.service;

import com.bank.credit.dto.CreditRequestDto;
import com.bank.credit.dto.CreditResponseDto;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;

/** Service interface for credit product operations. */
public interface CreditService {

    /** Returns all credits. */
    Observable<CreditResponseDto> findAll();

    /** Finds credit by ID. */
    Single<CreditResponseDto> findById(String id);

    /** Finds credits by customer. */
    Observable<CreditResponseDto> findByCustomerId(String customerId);

    /** Creates credit with PERSONAL/BUSINESS validation. */
    Single<CreditResponseDto> create(CreditRequestDto requestDto);

    /** Updates credit. */
    Single<CreditResponseDto> update(String id, CreditRequestDto requestDto);

    /** Deletes credit. */
    Completable delete(String id);
}
