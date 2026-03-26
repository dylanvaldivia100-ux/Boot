package com.bank.account.model;

/**
 * Possible statuses for a debit card associated to a bank account.
 */
public enum DebitCardStatus {

    /** Card is operational and can be used for payments. */
    ACTIVE,

    /** Card is temporarily blocked; payments are rejected. */
    BLOCKED,

    /** Card has been permanently cancelled and cannot be reactivated. */
    CANCELLED
}