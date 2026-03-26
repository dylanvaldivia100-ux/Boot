package com.bank.credit.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Credit entity representing a bank credit product. */
@Document(collection = "credits")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Credit {

    /** MongoDB identifier. */
    @Id
    private String id;

    /** Owning customer ID. */
    private String customerId;

    /** Customer type for validation. */
    private CustomerType customerType;

    /** Credit type: PERSONAL or BUSINESS. */
    private CreditType creditType;

    /** Total amount granted. */
    private BigDecimal amount;

    /** Remaining balance to pay. */
    private BigDecimal remainingBalance;

    /** Annual interest rate. */
    private BigDecimal interestRate;

    /** Status: ACTIVE, PAID or CANCELLED. */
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
