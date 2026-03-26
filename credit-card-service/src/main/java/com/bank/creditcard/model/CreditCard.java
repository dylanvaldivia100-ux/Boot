package com.bank.creditcard.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** CreditCard entity representing a personal or business credit card. */
@Document(collection = "credit_cards")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class CreditCard {

    /** MongoDB identifier. */
    @Id
    private String id;

    /** Owning customer ID. */
    private String customerId;

    /** Card type: PERSONAL or BUSINESS. */
    private CardType cardType;

    /** Unique card number. */
    @Indexed(unique = true)
    private String cardNumber;

    /** Total credit limit. */
    private BigDecimal creditLimit;

    /** Available credit. */
    private BigDecimal availableCredit;

    /** Consumed amount. */
    private BigDecimal consumedAmount;

    /** Card expiry date. */
    private LocalDate expiryDate;

    /** Status: ACTIVE or BLOCKED. */
    private String status;

    /** Creation timestamp. */
    private LocalDateTime createdAt;

    /** Last update timestamp. */
    private LocalDateTime updatedAt;
}
