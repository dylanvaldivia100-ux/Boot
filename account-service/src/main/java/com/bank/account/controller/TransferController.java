package com.bank.account.controller;

import com.bank.account.dto.TransferRequestDto;
import com.bank.account.dto.TransferResponseDto;
import com.bank.account.service.TransferService;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/** REST controller for bank transfer operations. */
@RestController
@RequestMapping("/api/v1/transfers")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Transfers", description = "Own-account and third-party bank transfers")
public class TransferController {

    /** Transfer service. */
    private final TransferService transferService;

    /** Executes a bank transfer. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Transfer between accounts (own or third-party)")
    public Single<TransferResponseDto> transfer(@RequestBody final TransferRequestDto req) {
        return transferService.transfer(req);
    }

    /** Returns transfers by source account. */
    @GetMapping("/account/{accountId}")
    @Operation(summary = "Get transfers by source account")
    public Observable<TransferResponseDto> findByAccount(@PathVariable final String accountId) {
        return transferService.findBySourceAccountId(accountId);
    }
}
