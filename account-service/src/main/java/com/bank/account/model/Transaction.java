package com.bank.account.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Transaction entity recording each deposit or withdrawal. */
@Document(collection = "transactions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Transaction {

    /** MongoDB identifier. */
    @Id
    private String id;

    /** Account ID. */
    private String accountId;

    /** Transaction type: DEPOSIT or WITHDRAWAL. */
    private TransactionType transactionType;

    /** Transaction amount. */
    private BigDecimal amount;

    /** Commission charged if free limit exceeded. */
    private BigDecimal commission;

    /** Balance after transaction. */
    private BigDecimal balanceAfter;

    /** Optional description. */
    private String description;

    /** Transaction date. */
    private LocalDateTime transactionDate;
}
