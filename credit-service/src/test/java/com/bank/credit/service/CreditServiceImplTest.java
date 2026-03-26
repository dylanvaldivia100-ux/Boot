package com.bank.credit.service;

import com.bank.credit.client.CustomerClient;
import com.bank.credit.dto.CreditRequestDto;
import com.bank.credit.dto.CreditResponseDto;
import com.bank.credit.model.*;
import com.bank.credit.repository.CreditRepository;
import com.bank.credit.service.impl.CreditServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import java.math.BigDecimal;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.*;

/** Unit tests for CreditServiceImpl. */
@ExtendWith(MockitoExtension.class)
class CreditServiceImplTest {

    /** Mocked credit repository. */
    @Mock
    private CreditRepository creditRepository;

    /** Mocked customer client. */
    @Mock
    private CustomerClient customerClient;

    /** Service under test. */
    @InjectMocks
    private CreditServiceImpl creditService;

    /** Sample credit entity. */
    private Credit sampleCredit;

    /** Initializes test data. */
    @BeforeEach
    void setUp() {
        sampleCredit = Credit.builder()
            .id("credit-001")
            .customerId("cust-001")
            .customerType(CustomerType.PERSONAL)
            .creditType(CreditType.PERSONAL)
            .amount(BigDecimal.valueOf(5000))
            .remainingBalance(BigDecimal.valueOf(5000))
            .status("ACTIVE")
            .build();
    }



}
