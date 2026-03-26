package com.bank.creditcard.exception;

/** Exception thrown when a credit card business rule is violated. */
public class BusinessRuleException extends RuntimeException {

    /**
     * Constructor.
     * @param message error message
     */
    public BusinessRuleException(final String message) {
        super(message);
    }
}
