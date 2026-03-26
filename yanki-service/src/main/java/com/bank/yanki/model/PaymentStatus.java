package com.bank.yanki.model;

/** Possible states of a Yanki wallet payment. */
public enum PaymentStatus {
    /**
     * Payment created; waiting for bank account debit/credit
     * confirmation via Kafka (only when a debit card is involved).
     */
    PENDING,
    /** All balance operations completed successfully. */
    COMPLETED,
    /** Payment failed due to insufficient funds or a bank operation error. */
    FAILED
}
