package com.bank.credit.controller;

import com.bank.credit.dto.PaymentRequestDto;
import com.bank.credit.dto.PaymentResponseDto;
import com.bank.credit.service.CreditPaymentService;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/** REST controller for credit payment operations. */
@RestController
@RequestMapping("/api/v1/credit-payments")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Credit Payments", description = "Credit payment operations")
public class CreditPaymentController {

    /** Credit payment service. */
    private final CreditPaymentService creditPaymentService;

    /** Makes a payment on a credit. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Make credit payment")
    public Single<PaymentResponseDto> makePayment(@RequestBody final PaymentRequestDto req) {
        return creditPaymentService.makePayment(req);
    }

    /** Returns payment history for a credit. */
    @GetMapping("/credit/{creditId}")
    @Operation(summary = "Get payment history")
    public Observable<PaymentResponseDto> findByCreditId(@PathVariable final String creditId) {
        return creditPaymentService.findByCreditId(creditId);
    }
}
