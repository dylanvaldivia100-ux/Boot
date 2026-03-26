package com.bank.creditcard.controller;

import com.bank.creditcard.dto.CreditCardTransactionRequestDto;
import com.bank.creditcard.dto.CreditCardTransactionResponseDto;
import com.bank.creditcard.service.CreditCardTransactionService;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/** REST controller for credit card transactions and reports. */
@RestController
@RequestMapping("/api/v1/credit-card-transactions")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Credit Card Transactions", description = "Consumptions, payments and reports")
public class CreditCardTransactionController {

    /** Credit card transaction service. */
    private final CreditCardTransactionService transactionService;

    /** Charges a consumption. */
    @PostMapping("/consume")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Charge consumption to credit card")
    public Single<CreditCardTransactionResponseDto> consume(
            @RequestBody final CreditCardTransactionRequestDto req) {
        return transactionService.consume(req);
    }

    /** Makes a payment. */
    @PostMapping("/pay")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Make payment on credit card")
    public Single<CreditCardTransactionResponseDto> pay(
            @RequestBody final CreditCardTransactionRequestDto req) {
        return transactionService.pay(req);
    }

    /** Returns full transaction history. */
    @GetMapping("/card/{creditCardId}")
    @Operation(summary = "Get transaction history")
    public Observable<CreditCardTransactionResponseDto> findByCard(
            @PathVariable final String creditCardId) {
        return transactionService.findByCreditCardId(creditCardId);
    }

    /** Returns last 10 transactions. */
    @GetMapping("/card/{creditCardId}/last10")
    @Operation(summary = "Get last 10 movements of a credit card")
    public Observable<CreditCardTransactionResponseDto> findLast10(
            @PathVariable final String creditCardId) {
        return transactionService.findLast10ByCreditCardId(creditCardId);
    }
}
