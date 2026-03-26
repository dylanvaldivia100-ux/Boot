package com.bank.customer.service;

import com.bank.customer.dto.CustomerRequestDto;
import com.bank.customer.dto.CustomerResponseDto;
import com.bank.customer.model.CustomerProfile;
import com.bank.customer.model.CustomerType;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;

/** Service interface defining business operations for customers. */
public interface CustomerService {

    /** Retrieves all customers. */
    Observable<CustomerResponseDto> findAll();

    /** Finds a customer by ID. */
    Single<CustomerResponseDto> findById(String id);

    /** Finds a customer by document number. */
    Single<CustomerResponseDto> findByDocumentNumber(String documentNumber);

    /** Finds customers by type. */
    Observable<CustomerResponseDto> findByCustomerType(CustomerType customerType);

    /** Finds customers by profile. */
    Observable<CustomerResponseDto> findByCustomerProfile(CustomerProfile customerProfile);

    /** Creates a new customer applying VIP/PYME validation rules. */
    Single<CustomerResponseDto> create(CustomerRequestDto requestDto);

    /** Updates an existing customer. */
    Single<CustomerResponseDto> update(String id, CustomerRequestDto requestDto);

    /** Deletes a customer by ID. */
    Completable delete(String id);
}
