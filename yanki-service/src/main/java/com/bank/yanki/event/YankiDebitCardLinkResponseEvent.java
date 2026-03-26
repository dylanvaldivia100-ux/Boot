package com.bank.yanki.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Event published to Kafka by account-service in response to a
 * {@link YankiDebitCardLinkRequestEvent}.
 * Consumed by yanki-service to finalize the wallet-debit card association.
 *
 * <p>Topic: yanki.debitcard.link.response</p>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class YankiDebitCardLinkResponseEvent {

    /** Yanki wallet identifier that initiated the link request. */
    private String walletId;

    /** Debit card number that was validated. */
    private String debitCardNumber;

    /**
     * Bank account identifier linked to the debit card.
     * Populated only when {@code success} is {@code true}.
     */
    private String accountId;

    /** {@code true} if the card was found and is active; {@code false} otherwise. */
    private boolean success;

    /** Human-readable error message when {@code success} is {@code false}. */
    private String errorMessage;

    /** Timestamp when the response was generated. */
    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();
}
