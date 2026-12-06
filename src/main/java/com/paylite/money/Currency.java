package com.paylite.money;

/**
 * An ISO-4217-style currency with a fixed number of minor units (e.g. cents).
 */
public enum Currency {
    USD(2),
    EUR(2),
    GBP(2),
    JPY(0);

    private final int minorUnits;

    Currency(int minorUnits) {
        this.minorUnits = minorUnits;
    }

    /** Number of decimal digits in the minor unit (2 for USD, 0 for JPY). */
    public int minorUnits() {
        return minorUnits;
    }
}
