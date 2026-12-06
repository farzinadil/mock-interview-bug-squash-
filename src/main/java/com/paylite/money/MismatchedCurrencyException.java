package com.paylite.money;

/** Thrown when an arithmetic operation mixes two different currencies. */
public class MismatchedCurrencyException extends RuntimeException {

    public MismatchedCurrencyException(Currency left, Currency right) {
        super("Cannot combine amounts in " + left + " and " + right);
    }
}
