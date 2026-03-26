package com.bank.account.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

/** DTO for bank transfer requests. */
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class TransferRequestDto {

    /** Source account identifier. */
    private String sourceAccountId;

    /** Destination account identifier. */
    private String destinationAccountId;

    /** Transfer amount. */
    private BigDecimal amount;

    /** Optional description. */
    private String description;
}
