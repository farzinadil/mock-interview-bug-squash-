package com.paylite.fees;

import com.paylite.money.Currency;
import com.paylite.money.Money;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FeeScheduleTest {

    private FeeSchedule schedule() {
        return new FeeSchedule(List.of(
                new FeeTier(0, 290, 30),        // 2.9% + 30c
                new FeeTier(100_00, 250, 30),   // 2.5% + 30c at/above $100
                new FeeTier(1_000_00, 210, 0))); // 2.1% at/above $1,000
    }

    @Test
    void usesBaseTierBelowFirstThreshold() {
        // $50 -> 2.9% + 30c = 1.45 + 0.30 = 1.75
        assertEquals(Money.ofMinor(175, Currency.USD),
                schedule().feeFor(Money.of(new java.math.BigDecimal("50.00"), Currency.USD)));
    }

    @Test
    void usesHigherTierExactlyAtItsThreshold() {
        // $100 is exactly the second tier's threshold, so it should price at 2.5% + 30c
        // = 2.50 + 0.30 = 2.80, NOT the base tier's 2.9% + 30c = 3.20.
        assertEquals(Money.ofMinor(280, Currency.USD),
                schedule().feeFor(Money.of(new java.math.BigDecimal("100.00"), Currency.USD)));
    }

    @Test
    void usesMiddleTierAboveItsThreshold() {
        // $500 -> 2.5% + 30c = 12.50 + 0.30 = 12.80
        assertEquals(Money.ofMinor(1280, Currency.USD),
                schedule().feeFor(Money.of(new java.math.BigDecimal("500.00"), Currency.USD)));
    }
}
