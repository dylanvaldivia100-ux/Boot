package com.bank.account.service;

import com.bank.account.dto.TransferRequestDto;
import com.bank.account.dto.TransferResponseDto;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;

/** Service interface for bank transfer operations. */
public interface TransferService {

    /**
     * Executes a transfer between two accounts.
     * Determines OWN_ACCOUNT or THIRD_PARTY automatically.
     */
    Single<TransferResponseDto> transfer(TransferRequestDto requestDto);

    /** Returns all transfers for a source account. */
    Observable<TransferResponseDto> findBySourceAccountId(String accountId);
}
