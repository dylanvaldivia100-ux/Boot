package com.bank.yanki.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Records every Yanki payment transaction.
 * Payments between wallets without linked debit cards are COMPLETED synchronously.
 * Payments involving at least one linked debit card start as PENDING and are
 * resolved asynchronously after the Kafka round-trip with account-service.
 */
@Document(collection = "yanki_payments")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WalletPayment {

    /** MongoDB document identifier. */
    @Id
    private String id;

    /** Phone number of the wallet that initiated the payment. */
    private String senderPhone;

    /** Phone number of the wallet that receives the payment. */
    private String receiverPhone;

    /** Amount transferred. */
    private BigDecimal amount;

    /** Optional payment description or reference. */
    private String description;

    /** Current status of this payment record. */
    @Builder.Default
    private PaymentStatus status = PaymentStatus.PENDING;

    /** Reason populated when status is FAILED. */
    private String failureReason;

    /**
     * Tracks whether the sender's bank account has been debited.
     * Only relevant when the sender has a linked debit card.
     */
    @Builder.Default
    private boolean senderBankDebited = false;

    /**
     * Tracks whether the receiver's bank account has been credited.
     * Only relevant when the receiver has a linked debit card.
     */
    @Builder.Default
    private boolean receiverBankCredited = false;

    /** Timestamp when the payment was initiated. */
    private LocalDateTime createdAt;

    /** Timestamp of the last status update. */
    private LocalDateTime updatedAt;
}
