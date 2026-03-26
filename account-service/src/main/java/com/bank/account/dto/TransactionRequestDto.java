package com.bank.account.dto;

import com.bank.account.model.TransactionType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

/** DTO for deposit and withdrawal requests. */
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class TransactionRequestDto {

    /** Account identifier. */
    private String accountId;

    /** Transaction type: DEPOSIT or WITHDRAWAL. */
    private TransactionType transactionType;

    /** Transaction amount. */
    private BigDecimal amount;

    /** Optional description. */
    private String description;
}
