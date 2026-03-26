package com.bank.customer.exception;

/** Exception thrown when a customer business rule is violated. */
public class BusinessRuleException extends RuntimeException {

    /**
     * Constructor with message.
     * @param message descriptive error message
     */
    public BusinessRuleException(final String message) {
        super(message);
    }
}
