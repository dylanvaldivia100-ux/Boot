package com.bank.account.dto;

import com.bank.account.model.AccountType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.util.List;

/** DTO for bank account creation requests. */
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class AccountRequestDto {

    /** Customer identifier. */
    private String customerId;

    /** Account type: SAVINGS, CURRENT or FIXED_TERM. */
    private AccountType accountType;

    /** Currency (default PEN). */
    private String currency;

    /** Maintenance fee for CURRENT accounts. */
    private BigDecimal maintenanceFee;

    /** Monthly movement limit for SAVINGS accounts. */
    private Integer monthlyMovementLimit;

    /** Day of month for FIXED_TERM movement. */
    private Integer allowedMovementDay;

    /** Minimum opening amount (can be zero). */
    private BigDecimal minimumOpeningAmount;

    /** Maximum free transactions before commission. */
    private Integer freeTransactionsLimit;

    /** Commission per transaction beyond free limit. */
    private BigDecimal commissionPerTransaction;

    /** Minimum daily average balance for VIP accounts. */
    private BigDecimal minimumDailyAverageBalance;

    /** Account holders for BUSINESS accounts. */
    private List<String> holders;

    /** Authorized signers for BUSINESS accounts. */
    private List<String> authorizedSigners;
}
