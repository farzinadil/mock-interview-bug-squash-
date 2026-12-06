package com.paylite.payments;

import com.paylite.money.Money;

import java.time.Instant;
import java.util.Objects;

/** An immutable record of money returned against a {@link Charge}. */
public final class Refund {

    private final String id;
    private final String chargeId;
    private final Money amount;
    private final Instant createdAt;

    public Refund(String id, String chargeId, Money amount, Instant createdAt) {
        this.id = Objects.requireNonNull(id, "id");
        this.chargeId = Objects.requireNonNull(chargeId, "chargeId");
        this.amount = Objects.requireNonNull(amount, "amount");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt");
    }

    public String id() {
        return id;
    }

    public String chargeId() {
        return chargeId;
    }

    public Money amount() {
        return amount;
    }

    public Instant createdAt() {
        return createdAt;
    }
}
