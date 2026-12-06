package com.paylite.payments;

import com.paylite.idempotency.IdempotencyKey;
import com.paylite.money.Money;

import java.util.Objects;

/** A request to charge a customer a given amount. */
public final class PaymentRequest {

    private final Money amount;
    private final IdempotencyKey idempotencyKey;

    public PaymentRequest(Money amount, IdempotencyKey idempotencyKey) {
        this.amount = Objects.requireNonNull(amount, "amount");
        this.idempotencyKey = Objects.requireNonNull(idempotencyKey, "idempotencyKey");
    }

    public Money amount() {
        return amount;
    }

    public IdempotencyKey idempotencyKey() {
        return idempotencyKey;
    }
}
