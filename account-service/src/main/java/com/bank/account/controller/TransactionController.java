package com.bank.account.controller;

import com.bank.account.dto.TransactionRequestDto;
import com.bank.account.dto.TransactionResponseDto;
import com.bank.account.service.TransactionService;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/** REST controller for deposit, withdrawal and movement history operations. */
@RestController
@RequestMapping("/api/v1/transactions")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Transactions", description = "Deposits, withdrawals and history")
public class TransactionController {

    /** Transaction service. */
    private final TransactionService transactionService;

    /** Processes a deposit. */
    @PostMapping("/deposit")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Deposit to account")
    public Single<TransactionResponseDto> deposit(@RequestBody final TransactionRequestDto req) {
        return transactionService.deposit(req);
    }

    /** Processes a withdrawal. */
    @PostMapping("/withdrawal")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Withdraw from account")
    public Single<TransactionResponseDto> withdraw(@RequestBody final TransactionRequestDto req) {
        return transactionService.withdraw(req);
    }

    /** Returns transaction history. */
    @GetMapping("/account/{accountId}")
    @Operation(summary = "Get account movement history")
    public Observable<TransactionResponseDto> findByAccount(@PathVariable final String accountId) {
        return transactionService.findByAccountId(accountId);
    }

    /** Returns last 10 transactions. */
    @GetMapping("/account/{accountId}/last10")
    @Operation(summary = "Get last 10 movements of a debit account")
    public Observable<TransactionResponseDto> findLast10(@PathVariable final String accountId) {
        return transactionService.findLast10ByAccountId(accountId);
    }
}
