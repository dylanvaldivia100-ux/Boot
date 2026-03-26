package com.bank.account.exception;

/** Exception thrown when withdrawal exceeds available balance. */
public class InsufficientBalanceException extends RuntimeException {

    /**
     * Constructor.
     * @param message error message
     */
    public InsufficientBalanceException(final String message) {
        super(message);
    }
}
