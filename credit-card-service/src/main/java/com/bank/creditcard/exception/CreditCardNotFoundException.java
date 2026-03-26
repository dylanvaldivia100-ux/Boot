package com.bank.creditcard.exception;

/** Exception thrown when a credit card is not found. */
public class CreditCardNotFoundException extends RuntimeException {

    /**
     * Constructor.
     * @param message error message
     */
    public CreditCardNotFoundException(final String message) {
        super(message);
    }
}
