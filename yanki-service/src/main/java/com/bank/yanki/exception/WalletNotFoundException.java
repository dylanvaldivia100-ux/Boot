package com.bank.yanki.exception;

/** Thrown when a wallet lookup finds no matching record. */
public class WalletNotFoundException extends RuntimeException {
    public WalletNotFoundException(final String message) {
        super(message);
    }
}
