package com.bank.credit.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Persists a third-party credit payment record in MongoDB.
 * Stored separately from CreditPayment to enable independent auditing
 * of payments made by customers who do not own the credit.
 */
@Document(collection = "third_party_payments")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ThirdPartyPayment {

    /** MongoDB identifier. */
    @Id
    private String id;

    /** Customer who made the payment (payer). */
    private String payerId;

    /** Credit that received the payment. */
    private String creditId;

    /** Customer who owns the credit. */
    private String creditOwnerId;

    /** Amount paid. */
    private BigDecimal amount;

    /** Remaining balance on the credit after this payment. */
    private BigDecimal remainingBalanceAfter;

    /** Optional payment description or reference. */
    private String description;

    /** Timestamp when the payment was recorded. */
    private LocalDateTime paymentDate;
}