package com.bank.creditcard.dto;

import com.bank.creditcard.model.CardType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** DTO returned in credit card responses. */
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class CreditCardResponseDto {

    /** Card identifier. */
    private String id;

    /** Customer identifier. */
    private String customerId;

    /** Card type. */
    private CardType cardType;

    /** Card number. */
    private String cardNumber;

    /** Credit limit. */
    private BigDecimal creditLimit;

    /** Available credit. */
    private BigDecimal availableCredit;

    /** Consumed amount. */
    private BigDecimal consumedAmount;

    /** Expiry date. */
    private LocalDate expiryDate;

    /** Status. */
    private String status;

    /** Creation timestamp. */
    private LocalDateTime createdAt;

    /** Last update timestamp. */
    private LocalDateTime updatedAt;
}
