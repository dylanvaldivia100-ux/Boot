package com.bank.account.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Event published to Kafka topic {@code yanki.payment.bank.response}
 * by account-service after processing a {@link YankiBankOperationRequestEvent}.
 * Consumed by yanki-service to update the Yanki payment status.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class YankiBankOperationResponseEvent {

    /** Yanki payment record identifier (matches the request). */
    private String paymentId;

    /** Operation type that was executed (DEBIT or CREDIT). */
    private String operationType;

    /** Bank account that was affected. */
    private String accountId;

    /** Account balance after the operation. Only populated when {@code success} is true. */
    private BigDecimal balanceAfter;

    /** {@code true} if the bank account operation completed successfully. */
    private boolean success;

    /** Error description when {@code success} is {@code false}. */
    private String errorMessage;

    /** Timestamp when the response was generated. */
    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();
}
