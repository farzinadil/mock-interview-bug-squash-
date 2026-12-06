package com.paylite.ledger;

import com.paylite.money.Currency;
import com.paylite.money.Money;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TransactionLogTest {

    private TransactionEntry entry(String id, long epochSecond) {
        return new TransactionEntry(id, TransactionType.CHARGE,
                Money.ofMinor(100, Currency.USD), Instant.ofEpochSecond(epochSecond));
    }

    @Test
    void preservesInsertionOrder() {
        TransactionLog log = new TransactionLog();
        log.record(entry("a", 100));
        log.record(entry("b", 200));
        log.record(entry("c", 300));

        assertEquals(List.of("a", "b", "c"), ids(log.getEntries()));
    }

    @Test
    void recentEntriesReturnsNewestFirst() {
        TransactionLog log = new TransactionLog();
        log.record(entry("a", 100));
        log.record(entry("b", 200));
        log.record(entry("c", 300));

        assertEquals(List.of("c", "b"), ids(log.recentEntries(2)));
    }

    @Test
    void readingRecentEntriesDoesNotReorderTheLog() {
        TransactionLog log = new TransactionLog();
        log.record(entry("a", 100));
        log.record(entry("b", 200));
        log.record(entry("c", 300));

        log.recentEntries(2); // read-only view of recent activity

        // The canonical log must still be in insertion order afterwards.
        assertEquals(List.of("a", "b", "c"), ids(log.getEntries()));
    }

    private static List<String> ids(List<TransactionEntry> entries) {
        return entries.stream().map(TransactionEntry::id).collect(Collectors.toList());
    }
}
