package com.bank.account.dto;

import com.bank.account.model.TransactionType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** DTO returned in transaction responses. */
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class TransactionResponseDto {

    /** Transaction identifier. */
    private String id;

    /** Account identifier. */
    private String accountId;

    /** Transaction type. */
    private TransactionType transactionType;

    /** Amount. */
    private BigDecimal amount;

    /** Commission applied (0 if within free limit). */
    private BigDecimal commission;

    /** Balance after transaction. */
    private BigDecimal balanceAfter;

    /** Description. */
    private String description;

    /** Transaction date. */
    private LocalDateTime transactionDate;
}
