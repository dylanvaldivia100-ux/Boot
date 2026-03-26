package com.bank.yanki.exception;

/** Thrown when a wallet has insufficient internal balance for a payment. */
public class InsufficientBalanceException extends RuntimeException {
    public InsufficientBalanceException(final String message) {
        super(message);
    }
}
