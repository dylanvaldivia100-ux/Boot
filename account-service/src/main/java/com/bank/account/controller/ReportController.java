package com.bank.account.controller;

import com.bank.account.dto.ProductReportDto;
import com.bank.account.dto.TransactionResponseDto;
import com.bank.account.service.ReportService;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;

/** REST controller for bank product reports. */
@RestController
@RequestMapping("/api/v1/reports")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Reports", description = "Bank product and movement reports")
public class ReportController {

    /** Report service. */
    private final ReportService reportService;

    /**
     * Generates complete product report in a time interval.
     * @param accountId account identifier
     * @param start start date-time (ISO format)
     * @param end end date-time (ISO format)
     * @return ProductReportDto
     */
    @GetMapping("/product/{accountId}")
    @Operation(summary = "Generate complete product report in time interval")
    public Single<ProductReportDto> productReport(
            @PathVariable final String accountId,
            @Parameter(description = "Start datetime ISO-8601")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            final LocalDateTime start,
            @Parameter(description = "End datetime ISO-8601")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            final LocalDateTime end) {
        log.debug("Product report for account={} from={} to={}", accountId, start, end);
        return reportService.generateProductReport(accountId, start, end);
    }

    /**
     * Returns last 10 movements of a debit account.
     * @param accountId account identifier
     * @return Observable of last 10 transactions
     */
    @GetMapping("/debit/{accountId}/last10")
    @Operation(summary = "Get last 10 movements of a debit account")
    public Observable<TransactionResponseDto> last10Movements(
            @PathVariable final String accountId) {
        return reportService.getLast10Movements(accountId);
    }
}
