package com.bank.credit.exception;

/** Exception thrown when a credit is not found. */
public class CreditNotFoundException extends RuntimeException {

    /**
     * Constructor.
     * @param message error message
     */
    public CreditNotFoundException(final String message) {
        super(message);
    }
}
