package com.bank.customer.service.impl;

import com.bank.customer.dto.CustomerRequestDto;
import com.bank.customer.dto.CustomerResponseDto;
import com.bank.customer.exception.BusinessRuleException;
import com.bank.customer.exception.CustomerNotFoundException;
import com.bank.customer.model.Customer;
import com.bank.customer.model.CustomerProfile;
import com.bank.customer.model.CustomerType;
import com.bank.customer.repository.CustomerRepository;
import com.bank.customer.service.CustomerService;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.adapter.rxjava.RxJava3Adapter;
import reactor.core.publisher.Mono;
import java.time.LocalDateTime;
import java.util.Optional;

/** Customer service implementation applying business rules including VIP and PYME profiles. */
@Service
@RequiredArgsConstructor
@Slf4j
public class CustomerServiceImpl implements CustomerService {

    /** Repository for customer persistence operations. */
    private final CustomerRepository customerRepository;

    /** {@inheritDoc} */
    @Override
    public Observable<CustomerResponseDto> findAll() {
        log.info("Retrieving all customers");
        return RxJava3Adapter.fluxToObservable(
            customerRepository.findAll().map(this::toDto));
    }

    /** {@inheritDoc} */
    @Override
    public Single<CustomerResponseDto> findById(final String id) {
        log.info("Retrieving customer id={}", id);
        return RxJava3Adapter.monoToSingle(
            customerRepository.findById(id)
                .switchIfEmpty(Mono.error(new CustomerNotFoundException("Customer not found: " + id)))
                .map(this::toDto));
    }

    /** {@inheritDoc} */
    @Override
    public Single<CustomerResponseDto> findByDocumentNumber(final String documentNumber) {
        log.info("Retrieving customer doc={}", documentNumber);
        return RxJava3Adapter.monoToSingle(
            customerRepository.findByDocumentNumber(documentNumber)
                .switchIfEmpty(Mono.error(
                    new CustomerNotFoundException("Customer not found: " + documentNumber)))
                .map(this::toDto));
    }

    /** {@inheritDoc} */
    @Override
    public Observable<CustomerResponseDto> findByCustomerType(final CustomerType customerType) {
        log.info("Retrieving customers type={}", customerType);
        return RxJava3Adapter.fluxToObservable(
            customerRepository.findByCustomerType(customerType).map(this::toDto));
    }

    /** {@inheritDoc} */
    @Override
    public Observable<CustomerResponseDto> findByCustomerProfile(
            final CustomerProfile customerProfile) {
        log.info("Retrieving customers profile={}", customerProfile);
        return RxJava3Adapter.fluxToObservable(
            customerRepository.findByCustomerProfile(customerProfile).map(this::toDto));
    }

    /** {@inheritDoc} */
    @Override
    public Single<CustomerResponseDto> create(final CustomerRequestDto req) {
        log.info("Creating customer doc={}", req.getDocumentNumber());
        return RxJava3Adapter.monoToSingle(
            customerRepository.existsByDocumentNumber(req.getDocumentNumber())
                .flatMap(exists -> {
                    if (Boolean.TRUE.equals(exists)) {
                        return Mono.error(new IllegalArgumentException(
                            "Document already registered: " + req.getDocumentNumber()));
                    }
                    return validateProfile(req);
                })
                .flatMap(valid -> {
                    Customer c = toEntity(req);
                    c.setStatus("ACTIVE");
                    c.setCreatedAt(LocalDateTime.now());
                    c.setUpdatedAt(LocalDateTime.now());
                    return customerRepository.save(c);
                })
                .map(this::toDto));
    }

    /** {@inheritDoc} */
    @Override
    public Single<CustomerResponseDto> update(final String id, final CustomerRequestDto req) {
        log.info("Updating customer id={}", id);
        return RxJava3Adapter.monoToSingle(
            customerRepository.findById(id)
                .switchIfEmpty(Mono.error(new CustomerNotFoundException("Customer not found: " + id)))
                .flatMap(existing -> {
                    existing.setName(req.getName());
                    existing.setEmail(req.getEmail());
                    existing.setPhone(req.getPhone());
                    existing.setAddress(req.getAddress());
                    existing.setBusinessName(req.getBusinessName());
                    if (req.getCustomerProfile() != null) {
                        existing.setCustomerProfile(req.getCustomerProfile());
                    }
                    existing.setUpdatedAt(LocalDateTime.now());
                    return customerRepository.save(existing);
                })
                .map(this::toDto));
    }

    /** {@inheritDoc} */
    @Override
    public Completable delete(final String id) {
        log.info("Deleting customer id={}", id);
        return RxJava3Adapter.monoToCompletable(
            customerRepository.findById(id)
                .switchIfEmpty(Mono.error(new CustomerNotFoundException("Customer not found: " + id)))
                .flatMap(c -> customerRepository.deleteById(id)));
    }

    /**
     * Validates profile rules:
     * VIP must be PERSONAL, PYME must be BUSINESS.
     * @param req the customer request
     * @return Mono of Boolean true when valid
     */
    private Mono<Boolean> validateProfile(final CustomerRequestDto req) {
        CustomerProfile profile = Optional.ofNullable(req.getCustomerProfile())
            .orElse(CustomerProfile.STANDARD);
        if (profile == CustomerProfile.VIP && req.getCustomerType() != CustomerType.PERSONAL) {
            return Mono.error(new BusinessRuleException("VIP profile is only for PERSONAL customers"));
        }
        if (profile == CustomerProfile.PYME && req.getCustomerType() != CustomerType.BUSINESS) {
            return Mono.error(new BusinessRuleException("PYME profile is only for BUSINESS customers"));
        }
        if (req.getCustomerType() == CustomerType.BUSINESS
            && (req.getBusinessName() == null || req.getBusinessName().isBlank())) {
            return Mono.error(new IllegalArgumentException("businessName is required for BUSINESS"));
        }
        return Mono.just(true);
    }

    /**
     * Maps Customer entity to response DTO.
     * @param c entity
     * @return DTO
     */
    private CustomerResponseDto toDto(final Customer c) {
        return CustomerResponseDto.builder()
            .id(c.getId())
            .name(c.getName())
            .documentType(c.getDocumentType())
            .documentNumber(c.getDocumentNumber())
            .email(c.getEmail())
            .phone(c.getPhone())
            .address(c.getAddress())
            .customerType(c.getCustomerType())
            .customerProfile(c.getCustomerProfile())
            .status(c.getStatus())
            .businessName(c.getBusinessName())
            .createdAt(c.getCreatedAt())
            .updatedAt(c.getUpdatedAt())
            .build();
    }

    /**
     * Maps request DTO to Customer entity.
     * @param req request DTO
     * @return entity
     */
    private Customer toEntity(final CustomerRequestDto req) {
        return Customer.builder()
            .name(req.getName())
            .documentType(req.getDocumentType())
            .documentNumber(req.getDocumentNumber())
            .email(req.getEmail())
            .phone(req.getPhone())
            .address(req.getAddress())
            .customerType(req.getCustomerType())
            .customerProfile(Optional.ofNullable(req.getCustomerProfile())
                .orElse(CustomerProfile.STANDARD))
            .businessName(req.getBusinessName())
            .build();
    }
}
