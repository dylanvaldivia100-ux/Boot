package com.bank.credit.dto;

import com.bank.credit.model.CreditType;
import com.bank.credit.model.CustomerType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** DTO returned in credit responses. */
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class CreditResponseDto {

    /** Credit identifier. */
    private String id;

    /** Customer identifier. */
    private String customerId;

    /** Customer type. */
    private CustomerType customerType;

    /** Credit type. */
    private CreditType creditType;

    /** Total amount. */
    private BigDecimal amount;

    /** Remaining balance. */
    private BigDecimal remainingBalance;

    /** Interest rate. */
    private BigDecimal interestRate;

    /** Status. */
    private String status;

    /** Start date. */
    private LocalDate startDate;

    /** End date. */
    private LocalDate endDate;

    /** Creation timestamp. */
    private LocalDateTime createdAt;

    /** Last update timestamp. */
    private LocalDateTime updatedAt;
}
