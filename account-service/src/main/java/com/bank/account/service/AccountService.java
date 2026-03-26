package com.bank.account.service;

import com.bank.account.dto.AccountRequestDto;
import com.bank.account.dto.AccountResponseDto;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;

/** Service interface for bank account operations. */
public interface AccountService {

    /** Returns all bank accounts. */
    Observable<AccountResponseDto> findAll();

    /** Finds account by internal ID. */
    Single<AccountResponseDto> findById(String id);

    /** Finds account by account number. */
    Single<AccountResponseDto> findByAccountNumber(String accountNumber);

    /** Finds all accounts for a customer. */
    Observable<AccountResponseDto> findByCustomerId(String customerId);

    /** Creates a new bank account with business rule and VIP/PYME validation. */
    Single<AccountResponseDto> create(AccountRequestDto requestDto);

    /** Updates holders and signers. */
    Single<AccountResponseDto> update(String id, AccountRequestDto requestDto);

    /** Deletes account by ID. */
    Completable delete(String id);
}
