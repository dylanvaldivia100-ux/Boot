package com.bank.creditcard.service;

import com.bank.creditcard.dto.CreditCardTransactionRequestDto;
import com.bank.creditcard.dto.CreditCardTransactionResponseDto;
import com.bank.creditcard.model.*;
import com.bank.creditcard.repository.CreditCardRepository;
import com.bank.creditcard.repository.CreditCardTransactionRepository;
import com.bank.creditcard.service.impl.CreditCardTransactionServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import java.math.BigDecimal;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.*;

/** Unit tests for CreditCardTransactionServiceImpl. */
@ExtendWith(MockitoExtension.class)
class CreditCardTransactionServiceImplTest {

    /** Mocked credit card repository. */
    @Mock
    private CreditCardRepository creditCardRepository;

    /** Mocked transaction repository. */
    @Mock
    private CreditCardTransactionRepository transactionRepository;

    /** Service under test. */
    @InjectMocks
    private CreditCardTransactionServiceImpl transactionService;

    /** Sample active credit card. */
    private CreditCard activeCard;

    /** Initializes test data. */
    @BeforeEach
    void setUp() {
        activeCard = CreditCard.builder()
            .id("card-001")
            .customerId("cust-001")
            .cardType(CardType.PERSONAL)
            .cardNumber("ABCD1234EFGH5678")
            .creditLimit(BigDecimal.valueOf(2000))
            .availableCredit(BigDecimal.valueOf(2000))
            .consumedAmount(BigDecimal.ZERO)
            .status("ACTIVE")
            .build();
    }

    /** Tests successful consumption within available credit. */
    @Test
    void shouldProcessConsumptionSuccessfully() {
        CreditCardTransaction savedTx = CreditCardTransaction.builder()
            .id("tx-001").creditCardId("card-001")
            .transactionType(CreditCardTransactionType.CONSUMPTION)
            .amount(BigDecimal.valueOf(500))
            .availableCreditAfter(BigDecimal.valueOf(1500))
            .build();

        when(creditCardRepository.findById("card-001")).thenReturn(Mono.just(activeCard));
        when(creditCardRepository.save(any())).thenReturn(Mono.just(activeCard));
        when(transactionRepository.save(any())).thenReturn(Mono.just(savedTx));

        CreditCardTransactionResponseDto result = transactionService.consume(
            CreditCardTransactionRequestDto.builder()
                .creditCardId("card-001")
                .amount(BigDecimal.valueOf(500))
                .transactionType(CreditCardTransactionType.CONSUMPTION)
                .build()
        ).blockingGet();

        assertNotNull(result);
        assertEquals(CreditCardTransactionType.CONSUMPTION, result.getTransactionType());
    }

    /** Tests that consumption exceeding credit limit is rejected. */
    @Test
    void shouldRejectConsumptionExceedingCreditLimit() {
        when(creditCardRepository.findById("card-001")).thenReturn(Mono.just(activeCard));

        try {
            transactionService.consume(
                CreditCardTransactionRequestDto.builder()
                    .creditCardId("card-001")
                    .amount(BigDecimal.valueOf(5000))
                    .build()
            ).blockingGet();
            fail("Expected exception not thrown");
        } catch (Exception e) {
            assertTrue(e.getMessage().contains("Insufficient credit"));
        }
    }
}
