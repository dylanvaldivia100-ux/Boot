package com.bank.account.dto;

import com.bank.account.model.AccountType;
import com.bank.account.model.CustomerProfile;
import com.bank.account.model.CustomerType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/** DTO returned in account responses. */
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class AccountResponseDto {

    /** Account identifier. */
    private String id;

    /** Customer identifier. */
    private String customerId;

    /** Customer type. */
    private CustomerType customerType;

    /** Customer profile. */
    private CustomerProfile customerProfile;

    /** Unique account number. */
    private String accountNumber;

    /** Account type. */
    private AccountType accountType;

    /** Current balance. */
    private BigDecimal balance;

    /** Currency. */
    private String currency;

    /** Status. */
    private String status;

    /** Minimum opening amount. */
    private BigDecimal minimumOpeningAmount;

    /** Maintenance fee. */
    private BigDecimal maintenanceFee;

    /** Monthly movement limit. */
    private Integer monthlyMovementLimit;

    /** Current month movements. */
    private Integer currentMonthMovements;

    /** Allowed movement day. */
    private Integer allowedMovementDay;

    /** Free transactions limit. */
    private Integer freeTransactionsLimit;

    /** Commission per extra transaction. */
    private BigDecimal commissionPerTransaction;

    /** Total transactions this month. */
    private Integer totalTransactions;

    /** Minimum daily average balance. */
    private BigDecimal minimumDailyAverageBalance;

    /** Account holders. */
    private List<String> holders;

    /** Authorized signers. */
    private List<String> authorizedSigners;

    /** Creation timestamp. */
    private LocalDateTime createdAt;

    /** Last update timestamp. */
    private LocalDateTime updatedAt;
}
