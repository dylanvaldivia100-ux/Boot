package com.bank.account.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import reactor.core.publisher.Mono;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/** Global exception handler for the Account Service. */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    /**
     * Handles AccountNotFoundException.
     * @param ex exception
     * @return 404 response
     */
    @ExceptionHandler(AccountNotFoundException.class)
    public Mono<ResponseEntity<Map<String, Object>>> handleNotFound(
            final AccountNotFoundException ex) {
        log.error("Account not found: {}", ex.getMessage());
        return Mono.just(build(HttpStatus.NOT_FOUND, ex.getMessage()));
    }

    /**
     * Handles BusinessRuleException.
     * @param ex exception
     * @return 422 response
     */
    @ExceptionHandler(BusinessRuleException.class)
    public Mono<ResponseEntity<Map<String, Object>>> handleBusiness(
            final BusinessRuleException ex) {
        log.error("Business rule: {}", ex.getMessage());
        return Mono.just(build(HttpStatus.UNPROCESSABLE_ENTITY, ex.getMessage()));
    }

    /**
     * Handles InsufficientBalanceException.
     * @param ex exception
     * @return 422 response
     */
    @ExceptionHandler(InsufficientBalanceException.class)
    public Mono<ResponseEntity<Map<String, Object>>> handleBalance(
            final InsufficientBalanceException ex) {
        log.error("Insufficient balance: {}", ex.getMessage());
        return Mono.just(build(HttpStatus.UNPROCESSABLE_ENTITY, ex.getMessage()));
    }

    /**
     * Handles generic exceptions.
     * @param ex exception
     * @return 500 response
     */
    @ExceptionHandler(Exception.class)
    public Mono<ResponseEntity<Map<String, Object>>> handleGeneric(final Exception ex) {
        log.error("Unexpected error: {}", ex.getMessage(), ex);
        return Mono.just(build(HttpStatus.INTERNAL_SERVER_ERROR, "Internal server error"));
    }

    /**
     * Builds standardized error response.
     * @param status HTTP status
     * @param message error message
     * @return response entity
     */
    private ResponseEntity<Map<String, Object>> build(
            final HttpStatus status, final String message) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now().toString());
        body.put("status", status.value());
        body.put("error", status.getReasonPhrase());
        body.put("message", message);
        return ResponseEntity.status(status).body(body);
    }
}
