package com.bank.creditcard.controller;

import com.bank.creditcard.dto.CreditCardRequestDto;
import com.bank.creditcard.dto.CreditCardResponseDto;
import com.bank.creditcard.service.CreditCardService;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/** REST controller for credit card CRUD operations. */
@RestController
@RequestMapping("/api/v1/credit-cards")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Credit Cards", description = "Manage personal and business credit cards")
public class CreditCardController {

    /** Credit card service. */
    private final CreditCardService creditCardService;

    /** Returns all cards. */
    @GetMapping
    @Operation(summary = "Get all credit cards")
    public Observable<CreditCardResponseDto> findAll() {
        return creditCardService.findAll();
    }

    /** Returns card by ID. */
    @GetMapping("/{id}")
    @Operation(summary = "Get card by ID")
    public Single<CreditCardResponseDto> findById(@PathVariable final String id) {
        return creditCardService.findById(id);
    }

    /** Returns cards by customer. */
    @GetMapping("/customer/{customerId}")
    @Operation(summary = "Get cards by customer")
    public Observable<CreditCardResponseDto> findByCustomer(
            @PathVariable final String customerId) {
        return creditCardService.findByCustomerId(customerId);
    }

    /** Creates new card. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create credit card")
    public Single<CreditCardResponseDto> create(@RequestBody final CreditCardRequestDto req) {
        return creditCardService.create(req);
    }

    /** Updates card. */
    @PutMapping("/{id}")
    @Operation(summary = "Update credit card")
    public Single<CreditCardResponseDto> update(
            @PathVariable final String id,
            @RequestBody final CreditCardRequestDto req) {
        return creditCardService.update(id, req);
    }

    /** Deletes card. */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete credit card")
    public Completable delete(@PathVariable final String id) {
        return creditCardService.delete(id);
    }
}
