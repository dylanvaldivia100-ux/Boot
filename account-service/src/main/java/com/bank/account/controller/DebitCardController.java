package com.bank.account.controller;

import com.bank.account.dto.DebitCardPaymentRequestDto;
import com.bank.account.dto.DebitCardPaymentResponseDto;
import com.bank.account.dto.DebitCardRequestDto;
import com.bank.account.dto.DebitCardResponseDto;
import com.bank.account.service.DebitCardService;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Reactive controller for debit card issuance and payment operations.
 */
@RestController
@RequestMapping("/api/v1/debit-cards")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Debit Cards",
        description = "Issue debit cards linked to bank accounts and process payments")
public class DebitCardController {

    /** Debit card service. */
    private final DebitCardService debitCardService;

    /**
     * Issues a new debit card linked to a bank account.
     * @param request accountId and customerId
     * @return Single with the new card details
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Issue a debit card linked to a bank account")
    public Single<DebitCardResponseDto> issueCard(
            @RequestBody final DebitCardRequestDto request) {
        log.debug("POST /api/v1/debit-cards accountId={}", request.getAccountId());
        return debitCardService.issueCard(request);
    }

    /**
     * Processes a payment using a debit card.
     * Applies the same commission and movement rules as a standard withdrawal.
     * @param request cardNumber, amount and description
     * @return Single with payment confirmation and balance after debit
     */
    @PostMapping("/pay")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Make a payment using a debit card")
    public Single<DebitCardPaymentResponseDto> pay(
            @RequestBody final DebitCardPaymentRequestDto request) {
        log.debug("POST /api/v1/debit-cards/pay cardNumber={} amount={}",
                request.getCardNumber(), request.getAmount());
        return debitCardService.pay(request);
    }

    /**
     * Returns all debit cards owned by a customer.
     * @param customerId customer identifier
     * @return Observable stream of debit cards
     */
    @GetMapping("/customer/{customerId}")
    @Operation(summary = "Get all debit cards for a customer")
    public Observable<DebitCardResponseDto> findByCustomer(
            @PathVariable final String customerId) {
        log.debug("GET /api/v1/debit-cards/customer/{}", customerId);
        return debitCardService.findByCustomerId(customerId);
    }

    /**
     * Returns all debit cards linked to a specific bank account.
     * @param accountId bank account identifier
     * @return Observable stream of debit cards
     */
    @GetMapping("/account/{accountId}")
    @Operation(summary = "Get all debit cards linked to a bank account")
    public Observable<DebitCardResponseDto> findByAccount(
            @PathVariable final String accountId) {
        log.debug("GET /api/v1/debit-cards/account/{}", accountId);
        return debitCardService.findByAccountId(accountId);
    }
}