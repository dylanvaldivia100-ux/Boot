package com.bank.customer.controller;

import com.bank.customer.dto.CustomerRequestDto;
import com.bank.customer.dto.CustomerResponseDto;
import com.bank.customer.model.CustomerProfile;
import com.bank.customer.model.CustomerType;
import com.bank.customer.service.CustomerService;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** REST controller for Customer CRUD and query operations. */
@RestController
@RequestMapping("/api/v1/customers")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Customers", description = "Bank customer management")
public class CustomerController {

    /** Customer business service. */
    private final CustomerService customerService;

    /** Returns all customers. */
    @GetMapping
    @Operation(summary = "Get all customers")
    public Observable<CustomerResponseDto> findAll() {
        log.debug("GET /api/v1/customers");
        return customerService.findAll();
    }

    /** Returns a customer by ID. */
    @GetMapping("/{id}")
    @Operation(summary = "Get customer by ID")
    public Single<CustomerResponseDto> findById(@PathVariable final String id) {
        return customerService.findById(id);
    }

    /** Returns a customer by document number. */
    @GetMapping("/document/{documentNumber}")
    @Operation(summary = "Get customer by document number")
    public Single<CustomerResponseDto> findByDocument(
            @PathVariable final String documentNumber) {
        return customerService.findByDocumentNumber(documentNumber);
    }

    /** Returns customers filtered by type. */
    @GetMapping("/type/{customerType}")
    @Operation(summary = "Get customers by type")
    public Observable<CustomerResponseDto> findByType(
            @PathVariable final CustomerType customerType) {
        return customerService.findByCustomerType(customerType);
    }

    /** Returns customers filtered by profile. */
    @GetMapping("/profile/{customerProfile}")
    @Operation(summary = "Get customers by profile (STANDARD, VIP, PYME)")
    public Observable<CustomerResponseDto> findByProfile(
            @PathVariable final CustomerProfile customerProfile) {
        return customerService.findByCustomerProfile(customerProfile);
    }

    /** Creates a new customer. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a new customer")
    public Single<CustomerResponseDto> create(@RequestBody final CustomerRequestDto req) {
        return customerService.create(req);
    }

    /** Updates an existing customer. */
    @PutMapping("/{id}")
    @Operation(summary = "Update a customer")
    public Single<CustomerResponseDto> update(
            @PathVariable final String id,
            @RequestBody final CustomerRequestDto req) {
        return customerService.update(id, req);
    }

    /** Deletes a customer. */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a customer")
    public Completable delete(@PathVariable final String id) {
        return customerService.delete(id);
    }
}
