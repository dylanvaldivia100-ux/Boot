package com.bank.yanki.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Event published to Kafka by yanki-service when a user requests
 * to link a bank debit card to their wallet.
 * Consumed by account-service, which validates the card and responds
 * with {@link YankiDebitCardLinkResponseEvent}.
 *
 * <p>Topic: yanki.debitcard.link.request</p>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class YankiDebitCardLinkRequestEvent {

    /** Yanki wallet identifier requesting the link. */
    private String walletId;

    /** 16-character debit card number to validate and link. */
    private String debitCardNumber;

    /** Timestamp when the link request was created. */
    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();
}
