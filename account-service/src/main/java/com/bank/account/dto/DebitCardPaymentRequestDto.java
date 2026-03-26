package com.bank.account.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * DTO for debit card payment requests.
 * A payment debits the linked bank account applying
 * the same commission and movement rules as a standard withdrawal.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DebitCardPaymentRequestDto {

    /** 16-character debit card number used to identify the card and its account. */
    private String cardNumber;

    /** Payment amount. Must be greater than zero. */
    private BigDecimal amount;

    /** Optional payment description or merchant reference. */
    private String description;
}