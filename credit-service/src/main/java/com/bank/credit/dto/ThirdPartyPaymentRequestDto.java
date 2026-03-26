package com.bank.credit.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * DTO for third-party credit payment requests.
 * Allows any customer (payer) to pay towards a credit
 * that belongs to a different customer (credit owner).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ThirdPartyPaymentRequestDto {

    /**
     * Identifier of the customer making the payment.
     * Must be different from the credit owner to qualify as third-party.
     */
    private String payerId;

    /** Identifier of the credit product to pay towards. */
    private String creditId;

    /** Amount to pay. Must be greater than zero and not exceed remaining balance. */
    private BigDecimal amount;

    /** Optional payment description or reference. */
    private String description;
}