package com.bank.credit.controller;

import com.bank.credit.dto.ThirdPartyPaymentRequestDto;
import com.bank.credit.dto.ThirdPartyPaymentResponseDto;
import com.bank.credit.service.ThirdPartyPaymentService;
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
 * Reactive controller for third-party credit payment operations.
 * Allows any customer to make a payment on a credit owned by another customer.
 */
@RestController
@RequestMapping("/api/v1/third-party-payments")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Third-Party Payments",
        description = "Pay any credit product regardless of ownership")
public class ThirdPartyPaymentController {

    /** Third-party payment service. */
    private final ThirdPartyPaymentService thirdPartyPaymentService;

    /**
     * Processes a third-party payment on a credit product.
     * The payer must be a valid active customer and different from the credit owner.
     * @param request payment details: payerId, creditId, amount, description
     * @return Single with the recorded payment
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Pay a third-party credit product",
            description = "Any customer can pay towards a credit they do not own")
    public Single<ThirdPartyPaymentResponseDto> makeThirdPartyPayment(
            @RequestBody final ThirdPartyPaymentRequestDto request) {
        log.debug("POST /api/v1/third-party-payments payerId={} creditId={}",
                request.getPayerId(), request.getCreditId());
        return thirdPartyPaymentService.makeThirdPartyPayment(request);
    }

    /**
     * Returns all third-party payments made by a specific customer.
     * @param payerId payer customer identifier
     * @return Observable stream of payment records
     */
    @GetMapping("/payer/{payerId}")
    @Operation(summary = "Get all third-party payments made by a customer")
    public Observable<ThirdPartyPaymentResponseDto> findByPayer(
            @PathVariable final String payerId) {
        log.debug("GET /api/v1/third-party-payments/payer/{}", payerId);
        return thirdPartyPaymentService.findByPayerId(payerId);
    }

    /**
     * Returns all third-party payments received by a specific credit.
     * @param creditId credit identifier
     * @return Observable stream of payment records
     */
    @GetMapping("/credit/{creditId}")
    @Operation(summary = "Get all third-party payments on a credit")
    public Observable<ThirdPartyPaymentResponseDto> findByCredit(
            @PathVariable final String creditId) {
        log.debug("GET /api/v1/third-party-payments/credit/{}", creditId);
        return thirdPartyPaymentService.findByCreditId(creditId);
    }
}