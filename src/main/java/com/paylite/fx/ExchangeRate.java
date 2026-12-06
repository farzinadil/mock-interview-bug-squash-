package com.paylite.fx;

import com.paylite.money.Currency;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * A directional conversion rate: {@code 1 unit of base == rate units of quote}.
 */
public final class ExchangeRate {

    private final Currency base;
    private final Currency quote;
    private final BigDecimal rate;

    public ExchangeRate(Currency base, Currency quote, BigDecimal rate) {
        this.base = Objects.requireNonNull(base, "base");
        this.quote = Objects.requireNonNull(quote, "quote");
        this.rate = Objects.requireNonNull(rate, "rate");
    }

    public Currency base() {
        return base;
    }

    public Currency quote() {
        return quote;
    }

    public BigDecimal rate() {
        return rate;
    }
}
