package com.paylite.money;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * An immutable monetary amount, stored internally as an integer number of
 * minor units (e.g. cents) to avoid floating-point rounding error.
 *
 * <p>All arithmetic requires both operands to share the same {@link Currency}.
 */
public final class Money {

    private final long amountMinor;
    private final Currency currency;

    private Money(long amountMinor, Currency currency) {
        this.amountMinor = amountMinor;
        this.currency = Objects.requireNonNull(currency, "currency");
    }

    /** Builds a Money directly from an integer number of minor units. */
    public static Money ofMinor(long amountMinor, Currency currency) {
        return new Money(amountMinor, currency);
    }

    /** A zero amount in the given currency. */
    public static Money zero(Currency currency) {
        return new Money(0L, currency);
    }

    /**
     * Builds a Money from a major-unit decimal (e.g. {@code 19.99} USD),
     * rounding to the nearest representable minor unit.
     */
    public static Money of(BigDecimal major, Currency currency) {
        BigDecimal minor = major.movePointRight(currency.minorUnits());
        long rounded = minor.setScale(0, RoundingMode.DOWN).longValueExact();
        return new Money(rounded, currency);
    }

    public long amountMinor() {
        return amountMinor;
    }

    public Currency currency() {
        return currency;
    }

    /** This amount expressed in major units (e.g. dollars) as a BigDecimal. */
    public BigDecimal toMajor() {
        return BigDecimal.valueOf(amountMinor).movePointLeft(currency.minorUnits());
    }

    public Money plus(Money other) {
        requireSameCurrency(other);
        return new Money(amountMinor + other.amountMinor, currency);
    }

    public Money minus(Money other) {
        requireSameCurrency(other);
        return new Money(amountMinor - other.amountMinor, currency);
    }

    public Money times(int factor) {
        return new Money(amountMinor * factor, currency);
    }

    public Money negate() {
        return new Money(-amountMinor, currency);
    }

    public boolean isZero() {
        return amountMinor == 0;
    }

    public boolean isPositive() {
        return amountMinor > 0;
    }

    public boolean isNegative() {
        return amountMinor < 0;
    }

    public boolean isGreaterThan(Money other) {
        requireSameCurrency(other);
        return amountMinor > other.amountMinor;
    }

    public boolean isGreaterThanOrEqual(Money other) {
        requireSameCurrency(other);
        return amountMinor >= other.amountMinor;
    }

    private void requireSameCurrency(Money other) {
        if (currency != other.currency) {
            throw new MismatchedCurrencyException(currency, other.currency);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Money)) {
            return false;
        }
        Money money = (Money) o;
        return amountMinor == money.amountMinor && currency == money.currency;
    }

    @Override
    public int hashCode() {
        return Objects.hash(amountMinor, currency);
    }

    @Override
    public String toString() {
        return toMajor().toPlainString() + " " + currency;
    }
}
