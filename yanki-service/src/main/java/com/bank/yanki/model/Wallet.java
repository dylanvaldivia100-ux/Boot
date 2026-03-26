package com.bank.yanki.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Yanki mobile wallet entity.
 * A wallet can be created by anyone (no bank account required).
 * It may optionally be linked to a bank debit card, in which case
 * all balance operations are forwarded to the associated bank account
 * via Kafka events instead of modifying the internal balance field.
 */
@Document(collection = "yanki_wallets")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Wallet {

    /** MongoDB document identifier. */
    @Id
    private String id;

    /** Identification document type (DNI, CEX, PASSPORT). */
    private DocumentType documentType;

    /** Identification document number — unique per wallet. */
    @Indexed(unique = true)
    private String documentNumber;

    /**
     * Mobile phone number used as the payment address.
     * Must be unique across all wallets.
     */
    @Indexed(unique = true)
    private String phoneNumber;

    /**
     * IMEI of the mobile device.
     * Enforces one wallet per physical device.
     */
    @Indexed(unique = true)
    private String imei;

    /** Contact email address. */
    @Indexed(unique = true)
    private String email;

    /**
     * Internal wallet balance.
     * Only used when no debit card is linked.
     * Defaults to zero on creation.
     */
    @Builder.Default
    private BigDecimal balance = BigDecimal.ZERO;

    /**
     * Debit card number associated with this wallet (optional).
     * When set, balance operations go directly to/from the bank account.
     */
    private String linkedDebitCardNumber;

    /**
     * Bank account identifier linked via the debit card.
     * Populated asynchronously after the debit card link Kafka round-trip completes.
     */
    private String linkedAccountId;

    /** Current wallet lifecycle status. */
    @Builder.Default
    private WalletStatus status = WalletStatus.ACTIVE;

    /** Timestamp when the wallet was created. */
    private LocalDateTime createdAt;

    /** Timestamp of the last modification. */
    private LocalDateTime updatedAt;
}
