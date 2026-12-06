package com.paylite.fx;

import com.paylite.money.Currency;
import com.paylite.money.Money;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Converts {@link Money} between currencies using a table of published rates.
 *
 * <p>Rates are registered in a single direction. A conversion in the opposite
 * direction reuses the same published rate by inverting it, so only one
 * {@link ExchangeRate} per currency pair needs to be configured.
 */
public final class FxConverter {

    private final Map<String, ExchangeRate> rates = new HashMap<>();

    public FxConverter(List<ExchangeRate> rates) {
        for (ExchangeRate rate : rates) {
            this.rates.put(key(rate.base(), rate.quote()), rate);
        }
    }

    /** Converts {@code amount} into {@code target}, rounding to the target's minor unit. */
    public Money convert(Money amount, Currency target) {
        if (amount.currency() == target) {
            return amount;
        }

        BigDecimal major = amount.toMajor();
        BigDecimal converted;

        ExchangeRate direct = rates.get(key(amount.currency(), target));
        if (direct != null) {
            converted = major.multiply(direct.rate());
        } else {
            ExchangeRate inverse = rates.get(key(target, amount.currency()));
            if (inverse == null) {
                throw new IllegalArgumentException(
                        "No exchange rate registered for " + amount.currency() + " -> " + target);
            }
            converted = major.divide(inverse.rate());
        }

        return Money.of(converted, target);
    }

    private static String key(Currency base, Currency quote) {
        return base + ":" + quote;
    }
}
