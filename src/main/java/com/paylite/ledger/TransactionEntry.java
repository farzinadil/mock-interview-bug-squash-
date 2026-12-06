package com.paylite.ledger;

import com.paylite.money.Money;

import java.time.Instant;
import java.util.Objects;

/** An immutable record of a single money movement in the ledger. */
public final class TransactionEntry {

    private final String id;
    private final TransactionType type;
    private final Money amount;
    private final Instant timestamp;

    public TransactionEntry(String id, TransactionType type, Money amount, Instant timestamp) {
        this.id = Objects.requireNonNull(id, "id");
        this.type = Objects.requireNonNull(type, "type");
        this.amount = Objects.requireNonNull(amount, "amount");
        this.timestamp = Objects.requireNonNull(timestamp, "timestamp");
    }

    public String id() {
        return id;
    }

    public TransactionType type() {
        return type;
    }

    public Money amount() {
        return amount;
    }

    public Instant timestamp() {
        return timestamp;
    }

    @Override
    public String toString() {
        return type + " " + amount + " @ " + timestamp;
    }
}
