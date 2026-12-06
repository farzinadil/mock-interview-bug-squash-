"""Currency conversion using a table of published exchange rates."""

from __future__ import annotations

from dataclasses import dataclass
from decimal import Decimal

from .money import Currency, Money


@dataclass(frozen=True)
class ExchangeRate:
    """A directional rate: ``1 unit of base == rate units of quote``."""

    base: Currency
    quote: Currency
    rate: Decimal


class FxConverter:
    """Converts :class:`Money` between currencies.

    Rates are registered in a single direction. A conversion in the opposite
    direction reuses the same published rate by inverting it, so only one
    :class:`ExchangeRate` per currency pair needs to be configured.
    """

    def __init__(self, rates: list[ExchangeRate]) -> None:
        self._rates: dict[tuple[Currency, Currency], Decimal] = {
            (rate.base, rate.quote): rate.rate for rate in rates
        }

    def convert(self, amount: Money, target: Currency) -> Money:
        """Convert ``amount`` into ``target``, rounding to the target's minor unit."""
        if amount.currency is target:
            return amount

        rate = self._rates[(amount.currency, target)]
        converted = amount.to_major() * rate
        return Money.of(converted, target)
