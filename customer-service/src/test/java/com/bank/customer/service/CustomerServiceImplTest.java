package com.bank.customer.service;

import com.bank.customer.dto.CustomerRequestDto;
import com.bank.customer.dto.CustomerResponseDto;
import com.bank.customer.model.Customer;
import com.bank.customer.model.CustomerProfile;
import com.bank.customer.model.CustomerType;
import com.bank.customer.repository.CustomerRepository;
import com.bank.customer.service.impl.CustomerServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

/** Unit tests for CustomerServiceImpl. */
@ExtendWith(MockitoExtension.class)
class CustomerServiceImplTest {

    /** Mocked customer repository. */
    @Mock
    private CustomerRepository customerRepository;

    /** Service under test. */
    @InjectMocks
    private CustomerServiceImpl customerService;

    /** Sample customer entity. */
    private Customer sampleCustomer;

    /** Sample request DTO. */
    private CustomerRequestDto requestDto;

    /** Initializes test data before each test. */
    @BeforeEach
    void setUp() {
        sampleCustomer = Customer.builder()
            .id("cust-001")
            .name("Juan Perez")
            .documentType("DNI")
            .documentNumber("12345678")
            .email("juan@example.com")
            .customerType(CustomerType.PERSONAL)
            .customerProfile(CustomerProfile.STANDARD)
            .status("ACTIVE")
            .build();

        requestDto = CustomerRequestDto.builder()
            .name("Juan Perez")
            .documentType("DNI")
            .documentNumber("12345678")
            .email("juan@example.com")
            .customerType(CustomerType.PERSONAL)
            .customerProfile(CustomerProfile.STANDARD)
            .build();
    }

    /** Tests successful creation of a STANDARD customer. */
    @Test
    void shouldCreateCustomerSuccessfully() {
        when(customerRepository.existsByDocumentNumber(anyString()))
            .thenReturn(Mono.just(false));
        when(customerRepository.save(any(Customer.class)))
            .thenReturn(Mono.just(sampleCustomer));

        CustomerResponseDto result = customerService.create(requestDto).blockingGet();

        assertNotNull(result);
        assertEquals("Juan Perez", result.getName());
        assertEquals(CustomerProfile.STANDARD, result.getCustomerProfile());
    }

    /**
     * Tests that creating a VIP customer with BUSINESS type throws an exception.
     * Single.blockingGet() throws RuntimeException wrapping the upstream error.
     */
    @Test
    void shouldRejectVipProfileForBusinessCustomer() {
        requestDto.setCustomerType(CustomerType.BUSINESS);
        requestDto.setCustomerProfile(CustomerProfile.VIP);
        requestDto.setBusinessName("Empresa SA");

        when(customerRepository.existsByDocumentNumber(anyString()))
            .thenReturn(Mono.just(false));

        // In RxJava3, Single.blockingGet() has no overload with a default value.
        // When the stream emits an error, blockingGet() wraps it in a RuntimeException.
        assertThrows(RuntimeException.class, () ->
            customerService.create(requestDto).blockingGet()
        );
    }

    /** Tests that creating a customer with a duplicate document throws an exception. */
    @Test
    void shouldRejectDuplicateDocumentNumber() {
        when(customerRepository.existsByDocumentNumber(anyString()))
            .thenReturn(Mono.just(true));

        assertThrows(RuntimeException.class, () ->
            customerService.create(requestDto).blockingGet()
        );
    }

    /** Tests findById returns correct DTO when customer exists. */
    @Test
    void shouldFindCustomerById() {
        when(customerRepository.findById("cust-001"))
            .thenReturn(Mono.just(sampleCustomer));

        CustomerResponseDto result = customerService.findById("cust-001").blockingGet();

        assertNotNull(result);
        assertEquals("cust-001", result.getId());
        assertEquals("Juan Perez", result.getName());
    }

    /** Tests findById throws exception when customer does not exist. */
    @Test
    void shouldThrowExceptionWhenCustomerNotFound() {
        when(customerRepository.findById("non-existent"))
            .thenReturn(Mono.empty());

        assertThrows(RuntimeException.class, () ->
            customerService.findById("non-existent").blockingGet()
        );
    }

    /** Tests findAll returns all customers as a list. */
    @Test
    void shouldReturnAllCustomers() {
        when(customerRepository.findAll())
            .thenReturn(Flux.just(sampleCustomer));

        int count = customerService.findAll().toList().blockingGet().size();
        assertEquals(1, count);
    }

    /** Tests findAll returns empty list when no customers exist. */
    @Test
    void shouldReturnEmptyListWhenNoCustomers() {
        when(customerRepository.findAll())
            .thenReturn(Flux.empty());

        int count = customerService.findAll().toList().blockingGet().size();
        assertEquals(0, count);
    }

    /** Tests findByDocumentNumber returns correct customer. */
    @Test
    void shouldFindCustomerByDocumentNumber() {
        when(customerRepository.findByDocumentNumber("12345678"))
            .thenReturn(Mono.just(sampleCustomer));

        CustomerResponseDto result = customerService
            .findByDocumentNumber("12345678")
            .blockingGet();

        assertNotNull(result);
        assertEquals("12345678", result.getDocumentNumber());
    }

    /** Tests update returns updated customer. */
    @Test
    void shouldUpdateCustomerSuccessfully() {
        Customer updatedCustomer = Customer.builder()
            .id("cust-001")
            .name("Juan Perez Updated")
            .documentType("DNI")
            .documentNumber("12345678")
            .email("juan.updated@example.com")
            .customerType(CustomerType.PERSONAL)
            .customerProfile(CustomerProfile.STANDARD)
            .status("ACTIVE")
            .build();

        when(customerRepository.findById("cust-001"))
            .thenReturn(Mono.just(sampleCustomer));
        when(customerRepository.save(any(Customer.class)))
            .thenReturn(Mono.just(updatedCustomer));

        CustomerRequestDto updateRequest = CustomerRequestDto.builder()
            .name("Juan Perez Updated")
            .email("juan.updated@example.com")
            .customerType(CustomerType.PERSONAL)
            .build();

        CustomerResponseDto result = customerService
            .update("cust-001", updateRequest)
            .blockingGet();

        assertNotNull(result);
        assertEquals("Juan Perez Updated", result.getName());
    }
}
