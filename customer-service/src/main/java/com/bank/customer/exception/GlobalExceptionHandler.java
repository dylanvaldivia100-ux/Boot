package com.bank.customer.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import reactor.core.publisher.Mono;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/** Global exception handler for the Customer Service. */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    /**
     * Handles CustomerNotFoundException with 404.
     * @param ex the exception
     * @return 404 response entity
     */
    @ExceptionHandler(CustomerNotFoundException.class)
    public Mono<ResponseEntity<Map<String, Object>>> handleCustomerNotFound(
            final CustomerNotFoundException ex) {
        log.error("Customer not found: {}", ex.getMessage());
        return Mono.just(build(HttpStatus.NOT_FOUND, ex.getMessage()));
    }

    /**
     * Handles BusinessRuleException with 422.
     * @param ex the exception
     * @return 422 response entity
     */
    @ExceptionHandler(BusinessRuleException.class)
    public Mono<ResponseEntity<Map<String, Object>>> handleBusinessRule(
            final BusinessRuleException ex) {
        log.error("Business rule violation: {}", ex.getMessage());
        return Mono.just(build(HttpStatus.UNPROCESSABLE_ENTITY, ex.getMessage()));
    }

    /**
     * Handles IllegalArgumentException with 400.
     * @param ex the exception
     * @return 400 response entity
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public Mono<ResponseEntity<Map<String, Object>>> handleIllegalArgument(
            final IllegalArgumentException ex) {
        log.error("Illegal argument: {}", ex.getMessage());
        return Mono.just(build(HttpStatus.BAD_REQUEST, ex.getMessage()));
    }

    /**
     * Handles generic exceptions with 500.
     * @param ex the exception
     * @return 500 response entity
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
