package com.bank.creditcard.dto;

import com.bank.creditcard.model.CreditCardTransactionType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

/** DTO for credit card consumption and payment requests. */
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class CreditCardTransactionRequestDto {

    /** Credit card identifier. */
    private String creditCardId;

    /** Transaction type: CONSUMPTION or PAYMENT. */
    private CreditCardTransactionType transactionType;

    /** Amount. */
    private BigDecimal amount;

    /** Optional description. */
    private String description;
}
