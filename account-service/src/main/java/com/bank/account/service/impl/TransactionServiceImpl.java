package com.bank.account.service.impl;

import com.bank.account.dto.TransactionRequestDto;
import com.bank.account.dto.TransactionResponseDto;
import com.bank.account.exception.AccountNotFoundException;
import com.bank.account.exception.BusinessRuleException;
import com.bank.account.exception.InsufficientBalanceException;
import com.bank.account.model.*;
import com.bank.account.repository.BankAccountRepository;
import com.bank.account.repository.TransactionRepository;
import com.bank.account.service.TransactionService;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.adapter.rxjava.RxJava3Adapter;
import reactor.core.publisher.Mono;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Transaction service with commission logic when free limit is exceeded. */
@Service
@RequiredArgsConstructor
@Slf4j
public class TransactionServiceImpl implements TransactionService {

    /** Bank account repository. */
    private final BankAccountRepository bankAccountRepository;

    /** Transaction repository. */
    private final TransactionRepository transactionRepository;

    /** {@inheritDoc} */
    @Override
    public Single<TransactionResponseDto> deposit(final TransactionRequestDto req) {
        log.info("Deposit {} to account={}", req.getAmount(), req.getAccountId());
        return RxJava3Adapter.monoToSingle(
            bankAccountRepository.findById(req.getAccountId())
                .switchIfEmpty(Mono.error(
                    new AccountNotFoundException("Account not found: " + req.getAccountId())))
                .flatMap(this::validateMovementRules)
                .flatMap(account -> processDeposit(account, req)));
    }

    /** {@inheritDoc} */
    @Override
    public Single<TransactionResponseDto> withdraw(final TransactionRequestDto req) {
        log.info("Withdrawal {} from account={}", req.getAmount(), req.getAccountId());
        return RxJava3Adapter.monoToSingle(
            bankAccountRepository.findById(req.getAccountId())
                .switchIfEmpty(Mono.error(
                    new AccountNotFoundException("Account not found: " + req.getAccountId())))
                .flatMap(this::validateMovementRules)
                .flatMap(account -> processWithdrawal(account, req)));
    }

    /** {@inheritDoc} */
    @Override
    public Observable<TransactionResponseDto> findByAccountId(final String accountId) {
        return RxJava3Adapter.fluxToObservable(
            transactionRepository.findByAccountIdOrderByTransactionDateDesc(accountId)
                .map(this::toDto));
    }

    /** {@inheritDoc} */
    @Override
    public Observable<TransactionResponseDto> findLast10ByAccountId(final String accountId) {
        return RxJava3Adapter.fluxToObservable(
            transactionRepository.findTop10ByAccountIdOrderByTransactionDateDesc(accountId)
                .map(this::toDto));
    }

    /**
     * Processes deposit: calculates commission, updates balance, saves transaction.
     * @param account the bank account
     * @param req deposit request
     * @return Mono of TransactionResponseDto
     */
    private Mono<TransactionResponseDto> processDeposit(
            final BankAccount account, final TransactionRequestDto req) {
        BigDecimal commission = calculateCommission(account);
        BigDecimal net = req.getAmount().subtract(commission);
        account.setBalance(account.getBalance().add(net));
        account.setCurrentMonthMovements(account.getCurrentMonthMovements() + 1);
        account.setTotalTransactions(account.getTotalTransactions() + 1);
        account.setUpdatedAt(LocalDateTime.now());
        return bankAccountRepository.save(account)
            .flatMap(saved -> saveTransaction(
                saved.getId(), TransactionType.DEPOSIT,
                req.getAmount(), commission, saved.getBalance(), req.getDescription()))
            .map(this::toDto);
    }

    /**
     * Processes withdrawal: validates balance, calculates commission, updates balance.
     * @param account the bank account
     * @param req withdrawal request
     * @return Mono of TransactionResponseDto
     */
    private Mono<TransactionResponseDto> processWithdrawal(
            final BankAccount account, final TransactionRequestDto req) {
        BigDecimal commission = calculateCommission(account);
        BigDecimal total = req.getAmount().add(commission);
        if (account.getBalance().compareTo(total) < 0) {
            return Mono.error(new InsufficientBalanceException(
                "Insufficient balance. Required: " + total + ", Available: " + account.getBalance()));
        }
        account.setBalance(account.getBalance().subtract(total));
        account.setCurrentMonthMovements(account.getCurrentMonthMovements() + 1);
        account.setTotalTransactions(account.getTotalTransactions() + 1);
        account.setUpdatedAt(LocalDateTime.now());
        return bankAccountRepository.save(account)
            .flatMap(saved -> saveTransaction(
                saved.getId(), TransactionType.WITHDRAWAL,
                req.getAmount(), commission, saved.getBalance(), req.getDescription()))
            .map(this::toDto);
    }

    /**
     * Calculates commission: 0 if within free limit, commissionPerTransaction otherwise.
     * @param account the bank account
     * @return commission amount
     */
    private BigDecimal calculateCommission(final BankAccount account) {
        int total = account.getTotalTransactions() != null ? account.getTotalTransactions() : 0;
        int freeLimit = account.getFreeTransactionsLimit() != null
            ? account.getFreeTransactionsLimit() : 5;
        if (total >= freeLimit) {
            return account.getCommissionPerTransaction() != null
                ? account.getCommissionPerTransaction() : BigDecimal.ZERO;
        }
        return BigDecimal.ZERO;
    }

    /**
     * Validates movement rules based on account type.
     * @param account the bank account
     * @return Mono of the validated account or error
     */
    private Mono<BankAccount> validateMovementRules(final BankAccount account) {
        if ("INACTIVE".equals(account.getStatus())) {
            return Mono.error(new BusinessRuleException("Account is inactive"));
        }
        if (account.getAccountType() == AccountType.SAVINGS) {
            int limit = account.getMonthlyMovementLimit() != null
                ? account.getMonthlyMovementLimit() : 5;
            int current = account.getCurrentMonthMovements() != null
                ? account.getCurrentMonthMovements() : 0;
            if (current >= limit) {
                return Mono.error(new BusinessRuleException(
                    "Monthly movement limit of " + limit + " reached"));
            }
        }
        if (account.getAccountType() == AccountType.FIXED_TERM) {
            int today = LocalDate.now().getDayOfMonth();
            int allowed = account.getAllowedMovementDay() != null
                ? account.getAllowedMovementDay() : 1;
            if (today != allowed) {
                return Mono.error(new BusinessRuleException(
                    "Fixed term only allows movements on day " + allowed));
            }
            int movements = account.getCurrentMonthMovements() != null
                ? account.getCurrentMonthMovements() : 0;
            if (movements >= 1) {
                return Mono.error(new BusinessRuleException(
                    "Fixed term allows only one movement per month"));
            }
        }
        return Mono.just(account);
    }

    /**
     * Saves a transaction record.
     * @param accountId account ID
     * @param type transaction type
     * @param amount base amount
     * @param commission commission applied
     * @param balanceAfter balance after transaction
     * @param description optional description
     * @return Mono of saved Transaction
     */
    private Mono<Transaction> saveTransaction(
            final String accountId,
            final TransactionType type,
            final BigDecimal amount,
            final BigDecimal commission,
            final BigDecimal balanceAfter,
            final String description) {
        return transactionRepository.save(Transaction.builder()
            .accountId(accountId)
            .transactionType(type)
            .amount(amount)
            .commission(commission)
            .balanceAfter(balanceAfter)
            .description(description)
            .transactionDate(LocalDateTime.now())
            .build());
    }

    /**
     * Maps Transaction to DTO.
     * @param t transaction entity
     * @return DTO
     */
    private TransactionResponseDto toDto(final Transaction t) {
        return TransactionResponseDto.builder()
            .id(t.getId())
            .accountId(t.getAccountId())
            .transactionType(t.getTransactionType())
            .amount(t.getAmount())
            .commission(t.getCommission())
            .balanceAfter(t.getBalanceAfter())
            .description(t.getDescription())
            .transactionDate(t.getTransactionDate())
            .build();
    }
}
