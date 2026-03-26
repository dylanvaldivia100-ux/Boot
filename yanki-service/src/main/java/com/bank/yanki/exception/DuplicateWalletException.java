package com.bank.yanki.exception;

/** Thrown when a wallet creation violates a uniqueness constraint. */
public class DuplicateWalletException extends RuntimeException {
    public DuplicateWalletException(final String message) {
        super(message);
    }
}
