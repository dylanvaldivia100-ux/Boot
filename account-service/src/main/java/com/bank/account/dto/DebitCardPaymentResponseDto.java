package com.bank.account.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO returned after a successful debit card payment.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DebitCardPaymentResponseDto {

    /** Unique identifier of the generated transaction record. */
    private String transactionId;

    /** Debit card used for the payment. */
    private String cardNumber;

    /** Bank account that was debited. */
    private String accountId;

    /** Payment amount before commission. */
    private BigDecimal amount;

    /** Commission applied if free transaction limit was exceeded. */
    private BigDecimal commission;

    /** Account balance after the payment. */
    private BigDecimal balanceAfter;

    /** Payment description or merchant reference. */
    private String description;

    /** Timestamp when the payment was processed. */
    private LocalDateTime paymentDate;
}