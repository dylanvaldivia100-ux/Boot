package com.bank.account.dto;

import com.bank.account.model.DebitCardStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DTO returned after debit card operations.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DebitCardResponseDto {

    /** Unique identifier of the debit card. */
    private String id;

    /** Bank account linked to this card. */
    private String accountId;

    /** Owner customer identifier. */
    private String customerId;

    /** 16-character auto-generated card number. */
    private String cardNumber;

    /** Current card status. */
    private DebitCardStatus status;

    /** Card expiry date. */
    private LocalDate expiryDate;

    /** Timestamp when the card was issued. */
    private LocalDateTime createdAt;

    /** Timestamp of the last status update. */
    private LocalDateTime updatedAt;
}