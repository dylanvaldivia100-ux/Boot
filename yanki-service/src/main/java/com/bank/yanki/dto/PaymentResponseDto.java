package com.bank.yanki.dto;

import com.bank.yanki.model.PaymentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Response DTO returned after initiating a Yanki payment. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentResponseDto {

    /** Payment record identifier. */
    private String id;

    /** Sender phone number. */
    private String senderPhone;

    /** Receiver phone number. */
    private String receiverPhone;

    /** Transfer amount. */
    private BigDecimal amount;

    /** Payment description. */
    private String description;

    /**
     * Payment status.
     * COMPLETED when neither wallet is linked to a debit card.
     * PENDING when a bank account operation is awaited via Kafka.
     */
    private PaymentStatus status;

    /** Failure reason — populated only when status is FAILED. */
    private String failureReason;

    /** Timestamp when the payment was initiated. */
    private LocalDateTime createdAt;
}
