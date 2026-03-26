package com.bank.credit.dto;

import com.bank.credit.model.CreditType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDate;

/** DTO for credit creation requests. */
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class CreditRequestDto {

    /** Customer identifier. */
    private String customerId;

    /** Credit type: PERSONAL or BUSINESS. */
    private CreditType creditType;

    /** Credit amount. */
    private BigDecimal amount;

    /** Annual interest rate. */
    private BigDecimal interestRate;

    /** Start date. */
    private LocalDate startDate;

    /** End date. */
    private LocalDate endDate;
}
