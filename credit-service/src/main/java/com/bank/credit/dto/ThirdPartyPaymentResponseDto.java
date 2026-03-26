package com.bank.credit.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO returned after a successful third-party credit payment.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ThirdPartyPaymentResponseDto {

    /** Unique identifier of the third-party payment record. */
    private String id;

    /** Identifier of the customer who made the payment. */
    private String payerId;

    /** Identifier of the credit that was paid. */
    private String creditId;

    /** Identifier of the customer who owns the credit. */
    private String creditOwnerId;

    /** Amount paid. */
    private BigDecimal amount;

    /** Remaining credit balance after this payment. */
    private BigDecimal remainingBalanceAfter;

    /** Optional payment description or reference. */
    private String description;

    /** Timestamp when the payment was processed. */
    private LocalDateTime paymentDate;
}