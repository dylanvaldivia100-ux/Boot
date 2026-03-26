package com.bank.credit.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** CreditPayment entity recording each payment on a credit. */
@Document(collection = "credit_payments")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class CreditPayment {

    /** MongoDB identifier. */
    @Id
    private String id;

    /** Credit this payment applies to. */
    private String creditId;

    /** Payment amount. */
    private BigDecimal amount;

    /** Remaining balance after payment. */
    private BigDecimal remainingBalanceAfter;

    /** Optional description. */
    private String description;

    /** Payment date. */
    private LocalDateTime paymentDate;
}
