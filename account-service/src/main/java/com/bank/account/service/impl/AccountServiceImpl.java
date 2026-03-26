package com.bank.account.service.impl;

import com.bank.account.client.CreditCardClient;
import com.bank.account.client.CreditClient;
import com.bank.account.client.CustomerClient;
import com.bank.account.dto.AccountRequestDto;
import com.bank.account.dto.AccountResponseDto;
import com.bank.account.exception.AccountNotFoundException;
import com.bank.account.exception.BusinessRuleException;
import com.bank.account.model.*;
import com.bank.account.repository.BankAccountRepository;
import com.bank.account.service.AccountService;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import reactor.adapter.rxjava.RxJava3Adapter;
import reactor.core.publisher.Mono;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/** Account service implementation with VIP/PYME, commission and business rule validations. */
@Service
@RequiredArgsConstructor
@Slf4j
public class AccountServiceImpl implements AccountService {

    /** Bank account repository. */
    private final BankAccountRepository bankAccountRepository;

    /** Customer service client. */
    private final CustomerClient customerClient;

    /** Credit card service client for VIP/PYME validation. */
    private final CreditCardClient creditCardClient;

    private final CreditClient creditClient;

    /** Default free transactions limit from config. */
    @Value("${account.defaults.free-transactions-limit:5}")
    private int defaultFreeTransactionsLimit;

    /** Default commission per transaction from config. */
    @Value("${account.defaults.commission-per-transaction:5.00}")
    private BigDecimal defaultCommission;

    /** {@inheritDoc} */
    @Override
    public Observable<AccountResponseDto> findAll() {
        log.info("Retrieving all bank accounts");
        return RxJava3Adapter.fluxToObservable(
            bankAccountRepository.findAll().map(this::toDto));
    }

    /** {@inheritDoc} */
    @Override
    public Single<AccountResponseDto> findById(final String id) {
        return RxJava3Adapter.monoToSingle(
            bankAccountRepository.findById(id)
                .switchIfEmpty(Mono.error(new AccountNotFoundException("Account not found: " + id)))
                .map(this::toDto));
    }

    /** {@inheritDoc} */
    @Override
    public Single<AccountResponseDto> findByAccountNumber(final String accountNumber) {
        return RxJava3Adapter.monoToSingle(
            bankAccountRepository.findByAccountNumber(accountNumber)
                .switchIfEmpty(Mono.error(
                    new AccountNotFoundException("Account not found: " + accountNumber)))
                .map(this::toDto));
    }

    /** {@inheritDoc} */
    @Override
    public Observable<AccountResponseDto> findByCustomerId(final String customerId) {
        return RxJava3Adapter.fluxToObservable(
            bankAccountRepository.findByCustomerId(customerId).map(this::toDto));
    }

    /** {@inheritDoc} */
    @Override
    public Single<AccountResponseDto> create(final AccountRequestDto req) {
        log.info("Creating {} account for customer={}", req.getAccountType(), req.getCustomerId());
        return RxJava3Adapter.monoToSingle(
                creditClient.hasOverdueDebt(req.getCustomerId())
                        .flatMap(hasOverdue -> hasOverdue
                                ? Mono.error(new BusinessRuleException(
                                "Customer has overdue debts and cannot acquire new bank accounts"))
                                : customerClient.getCustomerType(req.getCustomerId()))
                        .zipWith(customerClient.getCustomerProfile(req.getCustomerId()),
                                (type, profile) -> new Object[]{type, profile})
                        .flatMap(arr -> {
                            CustomerType type = (CustomerType) arr[0];
                            CustomerProfile profile = (CustomerProfile) arr[1];
                            return validateAndCreate(req, type, profile);
                        })
                        .map(this::toDto));
    }

    /** {@inheritDoc} */
    @Override
    public Single<AccountResponseDto> update(final String id, final AccountRequestDto req) {
        return RxJava3Adapter.monoToSingle(
            bankAccountRepository.findById(id)
                .switchIfEmpty(Mono.error(new AccountNotFoundException("Account not found: " + id)))
                .flatMap(existing -> {
                    existing.setHolders(req.getHolders());
                    existing.setAuthorizedSigners(req.getAuthorizedSigners());
                    existing.setUpdatedAt(LocalDateTime.now());
                    return bankAccountRepository.save(existing);
                })
                .map(this::toDto));
    }

    /** {@inheritDoc} */
    @Override
    public Completable delete(final String id) {
        return RxJava3Adapter.monoToCompletable(
            bankAccountRepository.findById(id)
                .switchIfEmpty(Mono.error(new AccountNotFoundException("Account not found: " + id)))
                .flatMap(a -> bankAccountRepository.deleteById(id)));
    }

    /**
     * Validates all business rules then creates the account.
     * Applies: PERSONAL/BUSINESS type rules, VIP/PYME credit card requirement.
     * @param req account request
     * @param type customer type
     * @param profile customer profile
     * @return Mono of saved BankAccount
     */
    private Mono<BankAccount> validateAndCreate(
            final AccountRequestDto req,
            final CustomerType type,
            final CustomerProfile profile) {
        return validateTypeRules(req, type)
            .flatMap(ok -> validateProfileRules(req, type, profile))
            .flatMap(ok -> bankAccountRepository.save(buildAccount(req, type, profile)));
    }

    /**
     * Validates type-based rules.
     * PERSONAL: max 1 SAVINGS, max 1 CURRENT.
     * BUSINESS: only CURRENT allowed.
     */
    private Mono<Boolean> validateTypeRules(
            final AccountRequestDto req, final CustomerType type) {
        AccountType at = req.getAccountType();
        String cid = req.getCustomerId();
        if (type == CustomerType.BUSINESS
                && (at == AccountType.SAVINGS || at == AccountType.FIXED_TERM)) {
            return Mono.error(new BusinessRuleException(
                "Business customers cannot open " + at + " accounts"));
        }
        if (type == CustomerType.PERSONAL
                && (at == AccountType.SAVINGS || at == AccountType.CURRENT)) {
            return bankAccountRepository.countByCustomerIdAndAccountType(cid, at)
                .flatMap(count -> count >= 1
                    ? Mono.error(new BusinessRuleException(
                        "Personal customers can only have one " + at + " account"))
                    : Mono.just(true));
        }
        return Mono.just(true);
    }

    /**
     * Validates profile-based rules.
     * VIP: requires active credit card.
     * PYME: requires active credit card.
     */
    private Mono<Boolean> validateProfileRules(
            final AccountRequestDto req,
            final CustomerType type,
            final CustomerProfile profile) {
        if ((profile == CustomerProfile.VIP && type == CustomerType.PERSONAL
                && req.getAccountType() == AccountType.SAVINGS)
            || (profile == CustomerProfile.PYME && type == CustomerType.BUSINESS
                && req.getAccountType() == AccountType.CURRENT)) {
            return creditCardClient.customerHasCreditCard(req.getCustomerId())
                .flatMap(has -> has ? Mono.just(true)
                    : Mono.error(new BusinessRuleException(
                        profile + " profile requires an active credit card")));
        }
        return Mono.just(true);
    }

    /**
     * Builds BankAccount entity applying defaults per type and profile.
     * @param req request DTO
     * @param type customer type
     * @param profile customer profile
     * @return BankAccount entity
     */
    private BankAccount buildAccount(
            final AccountRequestDto req,
            final CustomerType type,
            final CustomerProfile profile) {
        BigDecimal opening = req.getMinimumOpeningAmount() != null
            ? req.getMinimumOpeningAmount() : BigDecimal.ZERO;
        int freeLimit = req.getFreeTransactionsLimit() != null
            ? req.getFreeTransactionsLimit() : defaultFreeTransactionsLimit;
        BigDecimal commission = req.getCommissionPerTransaction() != null
            ? req.getCommissionPerTransaction() : defaultCommission;

        BankAccount.BankAccountBuilder b = BankAccount.builder()
            .customerId(req.getCustomerId())
            .customerType(type)
            .customerProfile(profile)
            .accountNumber(generateAccountNumber())
            .accountType(req.getAccountType())
            .balance(opening)
            .currency(req.getCurrency() != null ? req.getCurrency() : "PEN")
            .status("ACTIVE")
            .minimumOpeningAmount(opening)
            .freeTransactionsLimit(freeLimit)
            .commissionPerTransaction(commission)
            .totalTransactions(0)
            .currentMonthMovements(0)
            .holders(req.getHolders())
            .authorizedSigners(req.getAuthorizedSigners())
            .createdAt(LocalDateTime.now())
            .updatedAt(LocalDateTime.now());

        applyTypeDefaults(b, req, profile);
        return b.build();
    }

    /**
     * Applies type-specific defaults to builder.
     * @param b builder
     * @param req request
     * @param profile customer profile
     */
    private void applyTypeDefaults(
            final BankAccount.BankAccountBuilder b,
            final AccountRequestDto req,
            final CustomerProfile profile) {
        if (req.getAccountType() == AccountType.CURRENT) {
            BigDecimal fee = (profile == CustomerProfile.PYME)
                ? BigDecimal.ZERO
                : (req.getMaintenanceFee() != null ? req.getMaintenanceFee() : BigDecimal.ZERO);
            b.maintenanceFee(fee);
        }
        if (req.getAccountType() == AccountType.SAVINGS) {
            b.monthlyMovementLimit(
                req.getMonthlyMovementLimit() != null ? req.getMonthlyMovementLimit() : 5);
            if (profile == CustomerProfile.VIP) {
                b.minimumDailyAverageBalance(
                    req.getMinimumDailyAverageBalance() != null
                        ? req.getMinimumDailyAverageBalance() : BigDecimal.valueOf(500));
            }
        }
        if (req.getAccountType() == AccountType.FIXED_TERM) {
            b.allowedMovementDay(
                req.getAllowedMovementDay() != null ? req.getAllowedMovementDay() : 1);
        }
    }

    /**
     * Generates a unique account number.
     * @return account number string
     */
    private String generateAccountNumber() {
        return "ACC" + UUID.randomUUID().toString().replace("-", "").substring(0, 13).toUpperCase();
    }

    /**
     * Maps BankAccount to response DTO.
     * @param a entity
     * @return DTO
     */
    private AccountResponseDto toDto(final BankAccount a) {
        return AccountResponseDto.builder()
            .id(a.getId())
            .customerId(a.getCustomerId())
            .customerType(a.getCustomerType())
            .customerProfile(a.getCustomerProfile())
            .accountNumber(a.getAccountNumber())
            .accountType(a.getAccountType())
            .balance(a.getBalance())
            .currency(a.getCurrency())
            .status(a.getStatus())
            .minimumOpeningAmount(a.getMinimumOpeningAmount())
            .maintenanceFee(a.getMaintenanceFee())
            .monthlyMovementLimit(a.getMonthlyMovementLimit())
            .currentMonthMovements(a.getCurrentMonthMovements())
            .allowedMovementDay(a.getAllowedMovementDay())
            .freeTransactionsLimit(a.getFreeTransactionsLimit())
            .commissionPerTransaction(a.getCommissionPerTransaction())
            .totalTransactions(a.getTotalTransactions())
            .minimumDailyAverageBalance(a.getMinimumDailyAverageBalance())
            .holders(a.getHolders())
            .authorizedSigners(a.getAuthorizedSigners())
            .createdAt(a.getCreatedAt())
            .updatedAt(a.getUpdatedAt())
            .build();
    }
}
