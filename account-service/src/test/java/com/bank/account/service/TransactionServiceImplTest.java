package com.bank.account.service;

import com.bank.account.dto.TransactionRequestDto;
import com.bank.account.dto.TransactionResponseDto;
import com.bank.account.model.*;
import com.bank.account.repository.BankAccountRepository;
import com.bank.account.repository.TransactionRepository;
import com.bank.account.service.impl.TransactionServiceImpl;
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
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.*;

/** Unit tests for TransactionServiceImpl. */
@ExtendWith(MockitoExtension.class)
class TransactionServiceImplTest {

    /** Mocked bank account repository. */
    @Mock
    private BankAccountRepository bankAccountRepository;

    /** Mocked transaction repository. */
    @Mock
    private TransactionRepository transactionRepository;

    /** Service under test. */
    @InjectMocks
    private TransactionServiceImpl transactionService;

    /** Sample active savings account. */
    private BankAccount savingsAccount;

    /** Initializes test data. */
    @BeforeEach
    void setUp() {
        savingsAccount = BankAccount.builder()
            .id("acc-001")
            .customerId("cust-001")
            .accountType(AccountType.SAVINGS)
            .balance(BigDecimal.valueOf(1000))
            .status("ACTIVE")
            .monthlyMovementLimit(5)
            .currentMonthMovements(0)
            .freeTransactionsLimit(5)
            .commissionPerTransaction(BigDecimal.valueOf(5))
            .totalTransactions(0)
            .build();
    }

    /** Tests successful deposit without commission. */
    @Test
    void shouldDepositWithoutCommissionWithinFreeLimit() {
        Transaction savedTx = Transaction.builder()
            .id("tx-001").accountId("acc-001")
            .transactionType(TransactionType.DEPOSIT)
            .amount(BigDecimal.valueOf(500))
            .commission(BigDecimal.ZERO)
            .balanceAfter(BigDecimal.valueOf(1500))
            .build();

        when(bankAccountRepository.findById("acc-001")).thenReturn(Mono.just(savingsAccount));
        when(bankAccountRepository.save(any())).thenReturn(Mono.just(savingsAccount));
        when(transactionRepository.save(any())).thenReturn(Mono.just(savedTx));

        TransactionResponseDto result = transactionService.deposit(
            TransactionRequestDto.builder()
                .accountId("acc-001")
                .amount(BigDecimal.valueOf(500))
                .build()
        ).blockingGet();

        assertNotNull(result);
        assertEquals(BigDecimal.ZERO, result.getCommission());
    }

    /** Tests that commission is charged when free limit is exceeded. */
    @Test
    void shouldChargeCommissionWhenFreeTransactionsExceeded() {
        savingsAccount.setTotalTransactions(5);
        Transaction savedTx = Transaction.builder()
            .id("tx-002").accountId("acc-001")
            .transactionType(TransactionType.DEPOSIT)
            .amount(BigDecimal.valueOf(200))
            .commission(BigDecimal.valueOf(5))
            .balanceAfter(BigDecimal.valueOf(1195))
            .build();

        when(bankAccountRepository.findById("acc-001")).thenReturn(Mono.just(savingsAccount));
        when(bankAccountRepository.save(any())).thenReturn(Mono.just(savingsAccount));
        when(transactionRepository.save(any())).thenReturn(Mono.just(savedTx));

        TransactionResponseDto result = transactionService.deposit(
            TransactionRequestDto.builder()
                .accountId("acc-001")
                .amount(BigDecimal.valueOf(200))
                .build()
        ).blockingGet();

        assertNotNull(result);
        assertEquals(BigDecimal.valueOf(5), result.getCommission());
    }
}
