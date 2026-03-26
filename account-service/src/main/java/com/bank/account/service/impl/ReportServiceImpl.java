package com.bank.account.service.impl;

import com.bank.account.dto.ProductReportDto;
import com.bank.account.dto.TransactionResponseDto;
import com.bank.account.exception.AccountNotFoundException;
import com.bank.account.model.Transaction;
import com.bank.account.model.TransactionType;
import com.bank.account.repository.BankAccountRepository;
import com.bank.account.repository.TransactionRepository;
import com.bank.account.service.ReportService;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.adapter.rxjava.RxJava3Adapter;
import reactor.core.publisher.Mono;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/** Report service implementation using functional streams for data aggregation. */
@Service
@RequiredArgsConstructor
@Slf4j
public class ReportServiceImpl implements ReportService {

    /** Bank account repository. */
    private final BankAccountRepository bankAccountRepository;

    /** Transaction repository. */
    private final TransactionRepository transactionRepository;

    /** {@inheritDoc} */
    @Override
    public Single<ProductReportDto> generateProductReport(
            final String accountId,
            final LocalDateTime start,
            final LocalDateTime end) {
        log.info("Generating report for account={} from={} to={}", accountId, start, end);
        return RxJava3Adapter.monoToSingle(
            bankAccountRepository.findById(accountId)
                .switchIfEmpty(Mono.error(
                    new AccountNotFoundException("Account not found: " + accountId)))
                .flatMap(account ->
                    transactionRepository.findByAccountIdAndTransactionDateBetween(
                            accountId, start, end)
                        .collectList()
                        .map(transactions -> buildReport(account, transactions, start, end))));
    }

    /** {@inheritDoc} */
    @Override
    public Observable<TransactionResponseDto> getLast10Movements(final String accountId) {
        return RxJava3Adapter.fluxToObservable(
            transactionRepository.findTop10ByAccountIdOrderByTransactionDateDesc(accountId)
                .map(this::toTransactionDto));
    }

    /**
     * Builds a ProductReportDto from account and transactions using Stream API.
     * @param account bank account
     * @param transactions list of transactions in period
     * @param start report start
     * @param end report end
     * @return ProductReportDto
     */
    private ProductReportDto buildReport(
            final com.bank.account.model.BankAccount account,
            final List<Transaction> transactions,
            final LocalDateTime start,
            final LocalDateTime end) {

        BigDecimal totalDeposits = transactions.stream()
            .filter(t -> t.getTransactionType() == TransactionType.DEPOSIT)
            .map(Transaction::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalWithdrawals = transactions.stream()
            .filter(t -> t.getTransactionType() == TransactionType.WITHDRAWAL)
            .map(Transaction::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalCommissions = transactions.stream()
            .map(t -> t.getCommission() != null ? t.getCommission() : BigDecimal.ZERO)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<TransactionResponseDto> txDtos = transactions.stream()
            .map(this::toTransactionDto)
            .collect(Collectors.toList());

        return ProductReportDto.builder()
            .accountId(account.getId())
            .accountNumber(account.getAccountNumber())
            .accountType(account.getAccountType())
            .customerId(account.getCustomerId())
            .balance(account.getBalance())
            .startDate(start)
            .endDate(end)
            .totalDeposits(totalDeposits)
            .totalWithdrawals(totalWithdrawals)
            .totalCommissions(totalCommissions)
            .transactionCount(transactions.size())
            .transactions(txDtos)
            .build();
    }

    /**
     * Maps Transaction to DTO.
     * @param t transaction entity
     * @return DTO
     */
    private TransactionResponseDto toTransactionDto(final Transaction t) {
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
