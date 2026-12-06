"""An append-only log of ledger entries."""

from __future__ import annotations

from dataclasses import dataclass
from datetime import datetime
from enum import Enum, auto

from .money import Currency, Money


class TransactionType(Enum):
    CHARGE = auto()
    FEE = auto()
    REFUND = auto()


@dataclass(frozen=True)
class TransactionEntry:
    """An immutable record of a single money movement in the ledger."""

    id: str
    type: TransactionType
    amount: Money
    timestamp: datetime


class TransactionLog:
    """Preserves the order in which entries were recorded, and supports
    computing balances and reading back recent activity.
    """

    def __init__(self) -> None:
        self._entries: list[TransactionEntry] = []

    def record(self, entry: TransactionEntry) -> None:
        """Append an entry to the log."""
        self._entries.append(entry)

    def get_entries(self) -> list[TransactionEntry]:
        """All entries, in the order they were recorded."""
        return self._entries

    def balance(self, currency: Currency) -> Money:
        """Net balance across all entries in the given currency."""
        total = Money.zero(currency)
        for entry in self._entries:
            if entry.amount.currency is currency:
                total = total.plus(entry.amount)
        return total

    def recent_entries(self, n: int) -> list[TransactionEntry]:
        """The ``n`` most recent entries, newest first. Does not alter the
        recorded order returned by :meth:`get_entries`.
        """
        ordered = self.get_entries()
        ordered.sort(key=lambda entry: entry.timestamp, reverse=True)
        return ordered[:n]
