package com.bank.creditcard.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** CreditCardTransaction entity recording consumptions and payments. */
@Document(collection = "credit_card_transactions")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class CreditCardTransaction {

    /** MongoDB identifier. */
    @Id
    private String id;

    /** Credit card ID. */
    private String creditCardId;

    /** Transaction type: CONSUMPTION or PAYMENT. */
    private CreditCardTransactionType transactionType;

    /** Amount. */
    private BigDecimal amount;

    /** Available credit after transaction. */
    private BigDecimal availableCreditAfter;

    /** Optional description. */
    private String description;

    /** Transaction date. */
    private LocalDateTime transactionDate;
}
