package com.bank.customer.model;

/**
 * Customer sub-profile for additional business rules.
 * STANDARD: default, no special requirements.
 * VIP: personal - requires credit card and minimum daily average balance.
 * PYME: business - requires credit card and zero maintenance fee on current account.
 */
public enum CustomerProfile {
    /** Default profile with no special requirements. */
    STANDARD,
    /** Personal VIP profile: requires credit card + minimum daily average balance. */
    VIP,
    /** Business PYME profile: requires credit card + zero maintenance fee. */
    PYME
}
