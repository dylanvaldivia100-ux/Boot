package com.bank.customer.exception;

/** Exception thrown when a customer is not found. */
public class CustomerNotFoundException extends RuntimeException {

    /**
     * Constructor with message.
     * @param message descriptive error message
     */
    public CustomerNotFoundException(final String message) {
        super(message);
    }
}
