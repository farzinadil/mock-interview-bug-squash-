package com.paylite.account;

import com.paylite.money.Currency;
import com.paylite.money.Money;

import java.util.Objects;

/**
 * A single-currency account with a running balance. Credits increase the
 * balance; debits decrease it and are rejected if they would overdraw.
 */
public final class Account {

    private final String id;
    private final Currency currency;
    private Money balance;

    public Account(String id, Currency currency) {
        this.id = Objects.requireNonNull(id, "id");
        this.currency = Objects.requireNonNull(currency, "currency");
        this.balance = Money.zero(currency);
    }

    public String id() {
        return id;
    }

    public Currency currency() {
        return currency;
    }

    public Money balance() {
        return balance;
    }

    public void credit(Money amount) {
        requirePositive(amount);
        balance = balance.plus(amount);
    }

    public void debit(Money amount) {
        requirePositive(amount);
        if (amount.isGreaterThan(balance)) {
            throw new InsufficientFundsException(id, balance, amount);
        }
        balance = balance.minus(amount);
    }

    private void requirePositive(Money amount) {
        if (!amount.isPositive()) {
            throw new IllegalArgumentException("Amount must be positive, was " + amount);
        }
    }
}
