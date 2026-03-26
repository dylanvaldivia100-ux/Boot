package com.bank.account.controller;

import com.bank.account.dto.AccountRequestDto;
import com.bank.account.dto.AccountResponseDto;
import com.bank.account.service.AccountService;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/** REST controller for bank account CRUD operations. */
@RestController
@RequestMapping("/api/v1/accounts")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Bank Accounts", description = "Manage bank accounts")
public class AccountController {

    /** Account service. */
    private final AccountService accountService;

    /** Returns all accounts. */
    @GetMapping
    @Operation(summary = "Get all accounts")
    public Observable<AccountResponseDto> findAll() {
        return accountService.findAll();
    }

    /** Returns account by ID. */
    @GetMapping("/{id}")
    @Operation(summary = "Get account by ID")
    public Single<AccountResponseDto> findById(@PathVariable final String id) {
        return accountService.findById(id);
    }

    /** Returns account by account number. */
    @GetMapping("/number/{accountNumber}")
    @Operation(summary = "Get account by number")
    public Single<AccountResponseDto> findByNumber(@PathVariable final String accountNumber) {
        return accountService.findByAccountNumber(accountNumber);
    }

    /** Returns all accounts for a customer. */
    @GetMapping("/customer/{customerId}")
    @Operation(summary = "Get accounts by customer")
    public Observable<AccountResponseDto> findByCustomer(@PathVariable final String customerId) {
        return accountService.findByCustomerId(customerId);
    }

    /** Creates a new account. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create bank account")
    public Single<AccountResponseDto> create(@RequestBody final AccountRequestDto req) {
        return accountService.create(req);
    }

    /** Updates account holders and signers. */
    @PutMapping("/{id}")
    @Operation(summary = "Update account")
    public Single<AccountResponseDto> update(
            @PathVariable final String id,
            @RequestBody final AccountRequestDto req) {
        return accountService.update(id, req);
    }

    /** Deletes an account. */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete account")
    public Completable delete(@PathVariable final String id) {
        return accountService.delete(id);
    }
}
