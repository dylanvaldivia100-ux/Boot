package com.bank.creditcard.dto;

import com.bank.creditcard.model.CreditCardTransactionType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** DTO returned in credit card transaction responses. */
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class CreditCardTransactionResponseDto {

    /** Transaction identifier. */
    private String id;

    /** Credit card identifier. */
    private String creditCardId;

    /** Transaction type. */
    private CreditCardTransactionType transactionType;

    /** Amount. */
    private BigDecimal amount;

    /** Available credit after transaction. */
    private BigDecimal availableCreditAfter;

    /** Description. */
    private String description;

    /** Transaction date. */
    private LocalDateTime transactionDate;
}
