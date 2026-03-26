package com.bank.yanki.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for linking a bank debit card to a Yanki wallet.
 * Once linked, all balance operations are forwarded to the associated
 * bank account via Kafka instead of using the internal wallet balance.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LinkDebitCardRequestDto {

    /** 16-character bank debit card number to link. */
    private String debitCardNumber;
}
