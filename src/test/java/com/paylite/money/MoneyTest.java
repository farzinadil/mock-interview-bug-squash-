package com.paylite.money;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MoneyTest {

    @Test
    void addsAmountsInTheSameCurrency() {
        Money sum = Money.ofMinor(1000, Currency.USD).plus(Money.ofMinor(250, Currency.USD));
        assertEquals(Money.ofMinor(1250, Currency.USD), sum);
    }

    @Test
    void subtractsAmountsInTheSameCurrency() {
        Money diff = Money.ofMinor(1000, Currency.USD).minus(Money.ofMinor(250, Currency.USD));
        assertEquals(Money.ofMinor(750, Currency.USD), diff);
    }

    @Test
    void rejectsArithmeticAcrossCurrencies() {
        assertThrows(MismatchedCurrencyException.class,
                () -> Money.ofMinor(100, Currency.USD).plus(Money.ofMinor(100, Currency.EUR)));
    }

    @Test
    void convertsWholeMajorAmountsExactly() {
        assertEquals(Money.ofMinor(1999, Currency.USD),
                Money.of(new BigDecimal("19.99"), Currency.USD));
    }

    @Test
    void roundsHalfCentUpToNearestMinorUnit() {
        // 2.005 USD -> 200.5 cents -> rounds to 201 cents.
        assertEquals(Money.ofMinor(201, Currency.USD),
                Money.of(new BigDecimal("2.005"), Currency.USD));
    }

    @Test
    void roundsHalfUpForZeroDecimalCurrencies() {
        // JPY has no minor unit, so 150.5 yen rounds to 151.
        assertEquals(Money.ofMinor(151, Currency.JPY),
                Money.of(new BigDecimal("150.5"), Currency.JPY));
    }

    @Test
    void comparesAmounts() {
        assertTrue(Money.ofMinor(500, Currency.USD).isGreaterThan(Money.ofMinor(499, Currency.USD)));
        assertTrue(Money.ofMinor(500, Currency.USD).isGreaterThanOrEqual(Money.ofMinor(500, Currency.USD)));
    }
}
