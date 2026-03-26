package com.bank.account.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for debit card issuance requests.
 * The card number, expiry date and status are assigned automatically by the service.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DebitCardRequestDto {

    /** Bank account to link the new debit card to. */
    private String accountId;

    /** Owner customer identifier. */
    private String customerId;
}