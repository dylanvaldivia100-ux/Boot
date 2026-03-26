package com.bank.account.model;

/** Types of bank transfers. */
public enum TransferType {
    /** Transfer between accounts of the same customer. */
    OWN_ACCOUNT,
    /** Transfer to a third-party account in the same bank. */
    THIRD_PARTY
}
