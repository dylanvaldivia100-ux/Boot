package com.bank.account.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Domain event published to Kafka for debit card operations.
 * Event types: DEBIT_CARD_ISSUED, DEBIT_CARD_PAYMENT,
 *              DEBIT_CARD_BLOCKED, DEBIT_CARD_CANCELLED.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DebitCardEvent {

    /** Type of event that occurred. */
    private String eventType;

    /** Debit card identifier. */
    private String cardId;

    /** Card number involved in the event. */
    private String cardNumber;

    /** Associated bank account identifier. */
    private String accountId;

    /** Customer who owns the card. */
    private String customerId;

    /** Payment amount (only for DEBIT_CARD_PAYMENT events). */
    private BigDecimal amount;

    /** Account balance after the operation (only for payment events). */
    private BigDecimal balanceAfter;

    /** Timestamp when the event was generated. */
    private LocalDateTime timestamp;

    /**
     * Builds an issuance event when a new debit card is created.
     * @param cardId     card identifier
     * @param cardNumber card number
     * @param accountId  linked account
     * @param customerId card owner
     * @return populated DEBIT_CARD_ISSUED event
     */
    public static DebitCardEvent issued(
            final String cardId,
            final String cardNumber,
            final String accountId,
            final String customerId) {
        return DebitCardEvent.builder()
                .eventType("DEBIT_CARD_ISSUED")
                .cardId(cardId)
                .cardNumber(cardNumber)
                .accountId(accountId)
                .customerId(customerId)
                .timestamp(LocalDateTime.now())
                .build();
    }

    /**
     * Builds a payment event when a debit card payment is processed.
     * @param cardId      card identifier
     * @param cardNumber  card number
     * @param accountId   debited account
     * @param customerId  card owner
     * @param amount      payment amount
     * @param balanceAfter account balance after payment
     * @return populated DEBIT_CARD_PAYMENT event
     */
    public static DebitCardEvent payment(
            final String cardId,
            final String cardNumber,
            final String accountId,
            final String customerId,
            final BigDecimal amount,
            final BigDecimal balanceAfter) {
        return DebitCardEvent.builder()
                .eventType("DEBIT_CARD_PAYMENT")
                .cardId(cardId)
                .cardNumber(cardNumber)
                .accountId(accountId)
                .customerId(customerId)
                .amount(amount)
                .balanceAfter(balanceAfter)
                .timestamp(LocalDateTime.now())
                .build();
    }
}