package com.bank.account.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Event consumed from Kafka topic {@code yanki.debitcard.link.request}.
 * Published by yanki-service when a wallet requests debit card association.
 * account-service validates the card and responds with
 * {@link YankiDebitCardLinkResponseEvent}.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class YankiDebitCardLinkRequestEvent {

    /** Yanki wallet identifier requesting the link. */
    private String walletId;

    /** 16-character debit card number to validate. */
    private String debitCardNumber;

    /** Timestamp when the event was generated. */
    private LocalDateTime timestamp;
}
