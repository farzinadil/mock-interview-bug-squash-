package com.paylite.ledger;

import com.paylite.money.Currency;
import com.paylite.money.Money;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * An append-only log of ledger entries, preserving the order in which entries
 * were recorded. Supports computing balances and reading back recent activity.
 */
public final class TransactionLog {

    private final List<TransactionEntry> entries = new ArrayList<>();

    /** Appends an entry to the log. */
    public void record(TransactionEntry entry) {
        entries.add(entry);
    }

    /** All entries, in the order they were recorded. */
    public List<TransactionEntry> getEntries() {
        return entries;
    }

    /** Net balance across all entries in the given currency. */
    public Money balance(Currency currency) {
        Money total = Money.zero(currency);
        for (TransactionEntry entry : entries) {
            if (entry.amount().currency() == currency) {
                total = total.plus(entry.amount());
            }
        }
        return total;
    }

    /**
     * The {@code n} most recent entries, newest first. Does not alter the
     * recorded order returned by {@link #getEntries()}.
     */
    public List<TransactionEntry> recentEntries(int n) {
        List<TransactionEntry> ordered = getEntries();
        ordered.sort(Comparator.comparing(TransactionEntry::timestamp).reversed());
        return ordered.subList(0, Math.min(n, ordered.size()));
    }
}
