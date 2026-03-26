package com.bank.yanki.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Event published to Kafka by account-service in response to a
 * {@link YankiBankOperationRequestEvent}.
 * Consumed by yanki-service to update the payment status.
 *
 * <p>Topic: yanki.payment.bank.response</p>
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

    /** Account balance after the operation. Populated only when {@code success} is true. */
    private BigDecimal balanceAfter;

    /** {@code true} if the bank account operation succeeded. */
    private boolean success;

    /** Error description when {@code success} is {@code false}. */
    private String errorMessage;

    /** Timestamp when the response was generated. */
    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();
}
