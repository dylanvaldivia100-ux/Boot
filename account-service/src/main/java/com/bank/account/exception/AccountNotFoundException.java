package com.bank.account.exception;

/** Exception thrown when a bank account is not found. */
public class AccountNotFoundException extends RuntimeException {

    /**
     * Constructor.
     * @param message error message
     */
    public AccountNotFoundException(final String message) {
        super(message);
    }
}
