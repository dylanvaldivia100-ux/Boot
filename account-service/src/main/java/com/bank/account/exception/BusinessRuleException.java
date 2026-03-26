package com.bank.account.exception;

/** Exception thrown when a banking business rule is violated. */
public class BusinessRuleException extends RuntimeException {

    /**
     * Constructor.
     * @param message error message
     */
    public BusinessRuleException(final String message) {
        super(message);
    }
}
