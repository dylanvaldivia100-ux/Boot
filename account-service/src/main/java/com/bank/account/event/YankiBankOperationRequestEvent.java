package com.bank.account.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Event consumed from Kafka topic {@code yanki.payment.bank.request}.
 * Published by yanki-service when a Yanki payment requires a bank account
 * debit or credit. account-service executes the operation and responds with
 * {@link YankiBankOperationResponseEvent}.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class YankiBankOperationRequestEvent {

    /** Yanki payment record identifier for correlation. */
    private String paymentId;

    /**
     * Operation type:
     * <ul>
     *   <li>{@code DEBIT}  — withdraw from the bank account.</li>
     *   <li>{@code CREDIT} — deposit into the bank account.</li>
     * </ul>
     */
    private String operationType;

    /** Bank account on which the operation must be performed. */
    private String accountId;

    /** Amount to debit or credit. */
    private BigDecimal amount;

    /** Payment description stored in the generated transaction record. */
    private String description;

    /** Timestamp when the event was published. */
    private LocalDateTime timestamp;
}
