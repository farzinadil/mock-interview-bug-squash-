"""Money and currency primitives.

Amounts are stored as an integer number of minor units (e.g. cents) to avoid
floating-point rounding error. All arithmetic requires both operands to share
the same currency.
"""

from __future__ import annotations

from dataclasses import dataclass
from decimal import Decimal, ROUND_DOWN
from enum import Enum


class Currency(Enum):
    """An ISO-4217-style currency with a fixed number of minor units."""

    USD = ("USD", 2)
    EUR = ("EUR", 2)
    GBP = ("GBP", 2)
    JPY = ("JPY", 0)

    def __init__(self, code: str, minor_units: int) -> None:
        self.code = code
        self.minor_units = minor_units

    def __str__(self) -> str:
        return self.code


class MismatchedCurrencyError(Exception):
    """Raised when an operation mixes two different currencies."""

    def __init__(self, left: Currency, right: Currency) -> None:
        super().__init__(f"Cannot combine amounts in {left} and {right}")


@dataclass(frozen=True)
class Money:
    """An immutable monetary amount in a single currency."""

    amount_minor: int
    currency: Currency

    @classmethod
    def of_minor(cls, amount_minor: int, currency: Currency) -> "Money":
        """Build a Money directly from an integer number of minor units."""
        return cls(amount_minor, currency)

    @classmethod
    def zero(cls, currency: Currency) -> "Money":
        return cls(0, currency)

    @classmethod
    def of(cls, major, currency: Currency) -> "Money":
        """Build a Money from a major-unit decimal (e.g. ``"19.99"`` USD),
        rounding to the nearest representable minor unit.
        """
        minor = Decimal(major) * (10 ** currency.minor_units)
        rounded = int(minor.quantize(Decimal(1), rounding=ROUND_DOWN))
        return cls(rounded, currency)

    def to_major(self) -> Decimal:
        """This amount expressed in major units (e.g. dollars)."""
        return Decimal(self.amount_minor) / (Decimal(10) ** self.currency.minor_units)

    def _require_same_currency(self, other: "Money") -> None:
        if self.currency is not other.currency:
            raise MismatchedCurrencyError(self.currency, other.currency)

    def plus(self, other: "Money") -> "Money":
        self._require_same_currency(other)
        return Money(self.amount_minor + other.amount_minor, self.currency)

    def minus(self, other: "Money") -> "Money":
        self._require_same_currency(other)
        return Money(self.amount_minor - other.amount_minor, self.currency)

    def times(self, factor: int) -> "Money":
        return Money(self.amount_minor * factor, self.currency)

    def negate(self) -> "Money":
        return Money(-self.amount_minor, self.currency)

    def is_zero(self) -> bool:
        return self.amount_minor == 0

    def is_positive(self) -> bool:
        return self.amount_minor > 0

    def is_negative(self) -> bool:
        return self.amount_minor < 0

    def is_greater_than(self, other: "Money") -> bool:
        self._require_same_currency(other)
        return self.amount_minor > other.amount_minor

    def is_greater_than_or_equal(self, other: "Money") -> bool:
        self._require_same_currency(other)
        return self.amount_minor >= other.amount_minor

    def __str__(self) -> str:
        return f"{self.to_major()} {self.currency}"
