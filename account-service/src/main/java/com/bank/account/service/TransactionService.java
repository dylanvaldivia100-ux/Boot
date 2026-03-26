package com.bank.account.service;

import com.bank.account.dto.TransactionRequestDto;
import com.bank.account.dto.TransactionResponseDto;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;

/** Service interface for account transaction operations. */
public interface TransactionService {

    /** Processes a deposit with commission logic. */
    Single<TransactionResponseDto> deposit(TransactionRequestDto requestDto);

    /** Processes a withdrawal with commission logic. */
    Single<TransactionResponseDto> withdraw(TransactionRequestDto requestDto);

    /** Returns transaction history for an account. */
    Observable<TransactionResponseDto> findByAccountId(String accountId);

    /** Returns last 10 transactions for an account. */
    Observable<TransactionResponseDto> findLast10ByAccountId(String accountId);
}
