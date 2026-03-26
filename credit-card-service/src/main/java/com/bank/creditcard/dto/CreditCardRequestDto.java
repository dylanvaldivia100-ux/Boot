package com.bank.creditcard.dto;

import com.bank.creditcard.model.CardType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDate;

/** DTO for credit card creation requests. */
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class CreditCardRequestDto {

    /** Customer identifier. */
    private String customerId;

    /** Card type: PERSONAL or BUSINESS. */
    private CardType cardType;

    /** Credit limit. */
    private BigDecimal creditLimit;

    /** Expiry date. */
    private LocalDate expiryDate;
}
