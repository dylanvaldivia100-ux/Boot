package com.bank.yanki.model;

/** Possible lifecycle states of a Yanki wallet. */
public enum WalletStatus {
    /** Wallet is active and ready to transact. */
    ACTIVE,
    /** Wallet is temporarily suspended. */
    SUSPENDED,
    /** Debit card association is in progress (pending Kafka round-trip). */
    LINKING_CARD,
    /** Wallet has been cancelled. */
    CANCELLED
}
