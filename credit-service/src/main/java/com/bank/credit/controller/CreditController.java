package com.bank.credit.controller;

import com.bank.credit.dto.CreditRequestDto;
import com.bank.credit.dto.CreditResponseDto;
import com.bank.credit.service.CreditService;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/** REST controller for credit CRUD operations. */
@RestController
@RequestMapping("/api/v1/credits")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Credits", description = "Bank credit management")
public class CreditController {

    /** Credit service. */
    private final CreditService creditService;

    /** Returns all credits. */
    @GetMapping
    @Operation(summary = "Get all credits")
    public Observable<CreditResponseDto> findAll() {
        return creditService.findAll();
    }

    /** Returns credit by ID. */
    @GetMapping("/{id}")
    @Operation(summary = "Get credit by ID")
    public Single<CreditResponseDto> findById(@PathVariable final String id) {
        return creditService.findById(id);
    }

    /** Returns credits by customer. */
    @GetMapping("/customer/{customerId}")
    @Operation(summary = "Get credits by customer")
    public Observable<CreditResponseDto> findByCustomer(
            @PathVariable final String customerId) {
        return creditService.findByCustomerId(customerId);
    }

    /** Creates new credit. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create credit")
    public Single<CreditResponseDto> create(@RequestBody final CreditRequestDto req) {
        return creditService.create(req);
    }

    /** Updates credit. */
    @PutMapping("/{id}")
    @Operation(summary = "Update credit")
    public Single<CreditResponseDto> update(
            @PathVariable final String id,
            @RequestBody final CreditRequestDto req) {
        return creditService.update(id, req);
    }

    /** Deletes credit. */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete credit")
    public Completable delete(@PathVariable final String id) {
        return creditService.delete(id);
    }
}
