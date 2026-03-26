package com.bank.account.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DebitCard entity representing a physical or virtual debit card
 * linked to a bank account. Each account may have at most one ACTIVE card.
 */
@Document(collection = "debit_cards")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DebitCard {

    /** MongoDB identifier. */
    @Id
    private String id;

    /** Bank account this card is linked to. */
    private String accountId;

    /** Owner customer identifier. */
    private String customerId;

    /** Unique 16-character card number (auto-generated). */
    @Indexed(unique = true)
    private String cardNumber;

    /** Card status: ACTIVE, BLOCKED, or CANCELLED. */
    private DebitCardStatus status;

    /** Card expiry date (typically 4 years from issuance). */
    private LocalDate expiryDate;

    /** Creation timestamp. */
    private LocalDateTime createdAt;

    /** Last update timestamp. */
    private LocalDateTime updatedAt;
}