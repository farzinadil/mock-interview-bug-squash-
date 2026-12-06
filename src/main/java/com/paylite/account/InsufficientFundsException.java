package com.paylite.account;

import com.paylite.money.Money;

/** Thrown when a debit would overdraw an account. */
public class InsufficientFundsException extends RuntimeException {

    public InsufficientFundsException(String accountId, Money balance, Money attempted) {
        super("Account " + accountId + " has balance " + balance
                + " but a debit of " + attempted + " was attempted");
    }
}
