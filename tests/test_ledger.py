import unittest
from datetime import datetime, timezone

from paylite.ledger import TransactionEntry, TransactionLog, TransactionType
from paylite.money import Currency, Money


def entry(entry_id: str, epoch_second: int) -> TransactionEntry:
    return TransactionEntry(
        entry_id,
        TransactionType.CHARGE,
        Money.of_minor(100, Currency.USD),
        datetime.fromtimestamp(epoch_second, tz=timezone.utc),
    )


def ids(entries):
    return [e.id for e in entries]


class TransactionLogTest(unittest.TestCase):
    def build(self):
        log = TransactionLog()
        log.record(entry("a", 100))
        log.record(entry("b", 200))
        log.record(entry("c", 300))
        return log

    def test_preserves_insertion_order(self):
        self.assertEqual(["a", "b", "c"], ids(self.build().get_entries()))

    def test_recent_entries_returns_newest_first(self):
        self.assertEqual(["c", "b"], ids(self.build().recent_entries(2)))

    def test_reading_recent_entries_does_not_reorder_the_log(self):
        log = self.build()
        log.recent_entries(2)  # read-only view of recent activity
        # The canonical log must still be in insertion order afterwards.
        self.assertEqual(["a", "b", "c"], ids(log.get_entries()))


if __name__ == "__main__":
    unittest.main()
