package com.bank.account.service;

import com.bank.account.dto.ProductReportDto;
import com.bank.account.dto.TransactionResponseDto;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;
import java.time.LocalDateTime;

/** Service interface for report generation. */
public interface ReportService {

    /**
     * Generates a complete product report for an account in a time interval.
     * @param accountId the account identifier
     * @param start start of period
     * @param end end of period
     * @return Single with full report
     */
    Single<ProductReportDto> generateProductReport(
        String accountId, LocalDateTime start, LocalDateTime end);

    /**
     * Returns last 10 movements of a debit account.
     * @param accountId account identifier
     * @return Observable of last 10 transactions
     */
    Observable<TransactionResponseDto> getLast10Movements(String accountId);
}
