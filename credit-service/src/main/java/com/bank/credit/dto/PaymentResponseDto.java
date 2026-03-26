package com.bank.credit.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** DTO returned in payment responses. */
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class PaymentResponseDto {

    /** Payment identifier. */
    private String id;

    /** Credit identifier. */
    private String creditId;

    /** Payment amount. */
    private BigDecimal amount;

    /** Remaining balance after payment. */
    private BigDecimal remainingBalanceAfter;

    /** Description. */
    private String description;

    /** Payment date. */
    private LocalDateTime paymentDate;
}
