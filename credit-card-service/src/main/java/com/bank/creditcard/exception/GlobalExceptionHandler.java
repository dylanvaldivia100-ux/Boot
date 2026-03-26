package com.bank.creditcard.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import reactor.core.publisher.Mono;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/** Global exception handler for the Credit Card Service. */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    /**
     * Handles CreditCardNotFoundException with 404.
     * @param ex exception
     * @return 404 response
     */
    @ExceptionHandler(CreditCardNotFoundException.class)
    public Mono<ResponseEntity<Map<String, Object>>> handleNotFound(
            final CreditCardNotFoundException ex) {
        return Mono.just(build(HttpStatus.NOT_FOUND, ex.getMessage()));
    }

    /**
     * Handles BusinessRuleException with 422.
     * @param ex exception
     * @return 422 response
     */
    @ExceptionHandler(BusinessRuleException.class)
    public Mono<ResponseEntity<Map<String, Object>>> handleBusiness(
            final BusinessRuleException ex) {
        return Mono.just(build(HttpStatus.UNPROCESSABLE_ENTITY, ex.getMessage()));
    }

    /**
     * Handles InsufficientCreditException with 422.
     * @param ex exception
     * @return 422 response
     */
    @ExceptionHandler(InsufficientCreditException.class)
    public Mono<ResponseEntity<Map<String, Object>>> handleCredit(
            final InsufficientCreditException ex) {
        return Mono.just(build(HttpStatus.UNPROCESSABLE_ENTITY, ex.getMessage()));
    }

    /**
     * Handles generic exceptions with 500.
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
