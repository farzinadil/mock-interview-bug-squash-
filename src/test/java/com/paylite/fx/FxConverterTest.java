package com.paylite.fx;

import com.paylite.money.Currency;
import com.paylite.money.Money;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FxConverterTest {

    private FxConverter converter() {
        return new FxConverter(List.of(
                new ExchangeRate(Currency.USD, Currency.EUR, new BigDecimal("0.91"))));
    }

    @Test
    void convertsUsingTheDirectRate() {
        Money result = converter().convert(Money.of(new BigDecimal("100.00"), Currency.USD), Currency.EUR);
        assertEquals(Money.ofMinor(9100, Currency.EUR), result);
    }

    @Test
    void convertsUsingTheInverseRate() {
        // 100 EUR / 0.91 = 109.8901... -> 109.89 USD
        Money result = converter().convert(Money.of(new BigDecimal("100.00"), Currency.EUR), Currency.USD);
        assertEquals(Money.ofMinor(10989, Currency.USD), result);
    }

    @Test
    void rejectsUnknownCurrencyPairs() {
        assertThrows(IllegalArgumentException.class,
                () -> converter().convert(Money.of(new BigDecimal("100.00"), Currency.GBP), Currency.JPY));
    }
}
