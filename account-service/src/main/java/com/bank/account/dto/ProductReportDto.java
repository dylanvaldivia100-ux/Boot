package com.bank.account.dto;

import com.bank.account.model.AccountType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/** DTO for complete product report by time interval. */
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class ProductReportDto {

    /** Account identifier. */
    private String accountId;

    /** Account number. */
    private String accountNumber;

    /** Account type. */
    private AccountType accountType;

    /** Customer identifier. */
    private String customerId;

    /** Current balance. */
    private BigDecimal balance;

    /** Report start date. */
    private LocalDateTime startDate;

    /** Report end date. */
    private LocalDateTime endDate;

    /** Total deposits in period. */
    private BigDecimal totalDeposits;

    /** Total withdrawals in period. */
    private BigDecimal totalWithdrawals;

    /** Total commissions paid in period. */
    private BigDecimal totalCommissions;

    /** Number of transactions in period. */
    private long transactionCount;

    /** Transactions in period. */
    private List<TransactionResponseDto> transactions;
}
