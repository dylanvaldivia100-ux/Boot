package com.bank.account.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/** BankAccount entity representing any type of bank account. */
@Document(collection = "bank_accounts")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BankAccount {

    /** MongoDB identifier. */
    @Id
    private String id;

    /** Owning customer ID. */
    private String customerId;

    /** Customer type for local validation. */
    private CustomerType customerType;

    /** Customer sub-profile for VIP/PYME rules. */
    private CustomerProfile customerProfile;

    /** Unique account number. */
    @Indexed(unique = true)
    private String accountNumber;

    /** Account type: SAVINGS, CURRENT or FIXED_TERM. */
    private AccountType accountType;

    /** Current available balance. */
    private BigDecimal balance;

    /** Account currency (default PEN). */
    private String currency;

    /** Status: ACTIVE or INACTIVE. */
    private String status;

    /** Minimum opening amount (can be zero). */
    private BigDecimal minimumOpeningAmount;

    /** Monthly maintenance fee for CURRENT accounts. */
    private BigDecimal maintenanceFee;

    /** Monthly movement limit for SAVINGS accounts. */
    private Integer monthlyMovementLimit;

    /** Movements performed in current calendar month. */
    private Integer currentMonthMovements;

    /** Day of month for FIXED_TERM allowed movement. */
    private Integer allowedMovementDay;

    /** Maximum free transactions before commission applies. */
    private Integer freeTransactionsLimit;

    /** Commission charged per transaction beyond free limit. */
    private BigDecimal commissionPerTransaction;

    /** Total transactions performed this month. */
    private Integer totalTransactions;

    /** Minimum required daily average balance for VIP accounts. */
    private BigDecimal minimumDailyAverageBalance;

    /** Holders for BUSINESS accounts. */
    private List<String> holders;

    /** Authorized signers for BUSINESS accounts. */
    private List<String> authorizedSigners;

    /** Creation timestamp. */
    private LocalDateTime createdAt;

    /** Last update timestamp. */
    private LocalDateTime updatedAt;
}
