package com.bank.credit.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

/** DTO for credit payment requests. */
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class PaymentRequestDto {

    /** Credit identifier. */
    private String creditId;

    /** Payment amount. */
    private BigDecimal amount;

    /** Optional description. */
    private String description;
}
