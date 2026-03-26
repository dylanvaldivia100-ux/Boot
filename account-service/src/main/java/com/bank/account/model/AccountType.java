package com.bank.account.model;

/** Types of bank accounts. */
public enum AccountType {
    /** No maintenance fee; limited monthly movements. */
    SAVINGS,
    /** Has maintenance fee; unlimited movements. */
    CURRENT,
    /** One movement per specific day of month. */
    FIXED_TERM
}
