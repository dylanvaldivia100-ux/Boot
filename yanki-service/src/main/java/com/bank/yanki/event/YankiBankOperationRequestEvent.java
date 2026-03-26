package com.bank.yanki.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Event published to Kafka by yanki-service when a Yanki payment involves
 * a bank account (i.e., a wallet has a linked debit card).
 * Consumed by account-service, which executes the deposit or withdrawal
 * and responds with {@link YankiBankOperationResponseEvent}.
 *
 * <p>Topic: yanki.payment.bank.request</p>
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
     *   <li>{@code DEBIT}  — withdraw from the sender's bank account.</li>
     *   <li>{@code CREDIT} — deposit into the receiver's bank account.</li>
     * </ul>
     */
    private String operationType;

    /** Bank account on which the operation must be performed. */
    private String accountId;

    /** Amount to debit or credit. */
    private BigDecimal amount;

    /** Human-readable payment description stored in the transaction record. */
    private String description;

    /** Timestamp when the event was published. */
    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();
}
