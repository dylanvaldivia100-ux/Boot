package com.bank.creditcard.exception;

/** Exception thrown when consumption exceeds available credit. */
public class InsufficientCreditException extends RuntimeException {

    /**
     * Constructor.
     * @param message error message
     */
    public InsufficientCreditException(final String message) {
        super(message);
    }
}
