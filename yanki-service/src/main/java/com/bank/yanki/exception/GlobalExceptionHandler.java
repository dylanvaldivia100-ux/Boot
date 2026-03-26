package com.bank.yanki.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/** Centralised exception handler for the Yanki Service. */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    /**
     * Handles WalletNotFoundException → 404.
     * @param ex the exception
     * @return 404 response
     */
    @ExceptionHandler(WalletNotFoundException.class)
    public Mono<ResponseEntity<Map<String, Object>>> handleNotFound(
            final WalletNotFoundException ex) {
        log.warn("Wallet not found: {}", ex.getMessage());
        return Mono.just(build(HttpStatus.NOT_FOUND, ex.getMessage()));
    }

    /**
     * Handles DuplicateWalletException → 409.
     * @param ex the exception
     * @return 409 response
     */
    @ExceptionHandler(DuplicateWalletException.class)
    public Mono<ResponseEntity<Map<String, Object>>> handleDuplicate(
            final DuplicateWalletException ex) {
        log.warn("Duplicate wallet: {}", ex.getMessage());
        return Mono.just(build(HttpStatus.CONFLICT, ex.getMessage()));
    }

    /**
     * Handles InsufficientBalanceException → 422.
     * @param ex the exception
     * @return 422 response
     */
    @ExceptionHandler(InsufficientBalanceException.class)
    public Mono<ResponseEntity<Map<String, Object>>> handleBalance(
            final InsufficientBalanceException ex) {
        log.warn("Insufficient balance: {}", ex.getMessage());
        return Mono.just(build(HttpStatus.UNPROCESSABLE_ENTITY, ex.getMessage()));
    }

    /**
     * Handles any unhandled exception → 500.
     * @param ex the exception
     * @return 500 response
     */
    @ExceptionHandler(Exception.class)
    public Mono<ResponseEntity<Map<String, Object>>> handleGeneric(final Exception ex) {
        log.error("Unexpected error: {}", ex.getMessage(), ex);
        return Mono.just(build(HttpStatus.INTERNAL_SERVER_ERROR, "Internal server error"));
    }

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
