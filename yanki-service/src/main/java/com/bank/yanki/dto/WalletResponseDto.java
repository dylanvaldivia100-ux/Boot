package com.bank.yanki.dto;

import com.bank.yanki.model.DocumentType;
import com.bank.yanki.model.WalletStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Response DTO returned for all wallet operations. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WalletResponseDto {

    /** Wallet identifier. */
    private String id;

    /** Identification document type. */
    private DocumentType documentType;

    /** Identification document number. */
    private String documentNumber;

    /** Mobile phone number (payment address). */
    private String phoneNumber;

    /** Device IMEI. */
    private String imei;

    /** Contact email. */
    private String email;

    /**
     * Internal wallet balance.
     * Zero when a debit card is linked (bank account is used instead).
     */
    private BigDecimal balance;

    /** Linked debit card number (masked for security). */
    private String linkedDebitCardNumber;

    /**
     * Indicates whether this wallet is linked to a bank debit card.
     * When true, payments use the bank account balance.
     */
    private boolean linkedToDebitCard;

    /** Current wallet status. */
    private WalletStatus status;

    /** Creation timestamp. */
    private LocalDateTime createdAt;

    /** Last update timestamp. */
    private LocalDateTime updatedAt;
}
