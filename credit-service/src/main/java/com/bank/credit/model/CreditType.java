package com.bank.credit.model;

/** Types of bank credits. */
public enum CreditType {
    /** Personal credit: max one per customer. */
    PERSONAL,
    /** Business credit: multiple allowed. */
    BUSINESS
}
