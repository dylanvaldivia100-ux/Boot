package com.bank.customer.repository;

import com.bank.customer.model.Customer;
import com.bank.customer.model.CustomerProfile;
import com.bank.customer.model.CustomerType;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/** Reactive MongoDB repository for Customer entities. */
public interface CustomerRepository extends ReactiveMongoRepository<Customer, String> {

    /** Finds a customer by document number. */
    Mono<Customer> findByDocumentNumber(String documentNumber);

    /** Finds all customers by type. */
    Flux<Customer> findByCustomerType(CustomerType customerType);

    /** Finds all customers by profile. */
    Flux<Customer> findByCustomerProfile(CustomerProfile customerProfile);

    /** Finds all customers by status. */
    Flux<Customer> findByStatus(String status);

    /** Checks if document number already exists. */
    Mono<Boolean> existsByDocumentNumber(String documentNumber);
}
