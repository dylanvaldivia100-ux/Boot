package com.bank.credit.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Domain event published to Kafka when a third-party credit payment is processed.
 * Consumed by interested services without direct REST coupling.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ThirdPartyCreditPaymentEvent {

    /** Event type identifier: THIRD_PARTY_CREDIT_PAYMENT. */
    private String eventType;

    /** Unique identifier of the payment record. */
    private String paymentId;

    /** Customer who made the payment. */
    private String payerId;

    /** Credit that received the payment. */
    private String creditId;

    /** Customer who owns the credit. */
    private String creditOwnerId;

    /** Amount paid in this transaction. */
    private BigDecimal amount;

    /** Remaining credit balance after the payment. */
    private BigDecimal remainingBalanceAfter;

    /** Timestamp when the event was generated. */
    private LocalDateTime timestamp;

    /**
     * Factory method to build the event from payment data.
     * @param paymentId  payment record ID
     * @param payerId    payer customer ID
     * @param creditId   target credit ID
     * @param ownerId    credit owner ID
     * @param amount     amount paid
     * @param balance    remaining balance after payment
     * @return populated event instance
     */
    public static ThirdPartyCreditPaymentEvent of(
            final String paymentId,
            final String payerId,
            final String creditId,
            final String ownerId,
            final BigDecimal amount,
            final BigDecimal balance) {
        return ThirdPartyCreditPaymentEvent.builder()
                .eventType("THIRD_PARTY_CREDIT_PAYMENT")
                .paymentId(paymentId)
                .payerId(payerId)
                .creditId(creditId)
                .creditOwnerId(ownerId)
                .amount(amount)
                .remainingBalanceAfter(balance)
                .timestamp(LocalDateTime.now())
                .build();
    }
}