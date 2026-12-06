"""Tiered processing fees."""

from __future__ import annotations

from dataclasses import dataclass
from decimal import Decimal

from .money import Money


@dataclass(frozen=True)
class FeeTier:
    """A single pricing tier.

    A tier applies to a charge when the charge amount is at least
    ``threshold_minor``. The fee is ``fixed_fee_minor`` plus
    ``basis_points`` / 100 percent of the charge. For example a tier of
    ``(threshold=0, bps=290, fixed=30)`` charges 2.9% + 30c.
    """

    threshold_minor: int
    basis_points: int
    fixed_fee_minor: int


class FeeSchedule:
    """A tiered fee schedule. Larger charges can qualify for cheaper tiers.

    The schedule must contain a base tier with threshold 0 so that every charge
    matches at least one tier.
    """

    def __init__(self, tiers: list[FeeTier]) -> None:
        if not tiers:
            raise ValueError("A fee schedule needs at least one tier")
        ordered = sorted(tiers, key=lambda tier: tier.threshold_minor)
        if ordered[0].threshold_minor != 0:
            raise ValueError("A fee schedule needs a base tier with threshold 0")
        self._tiers = ordered

    def fee_for(self, amount: Money) -> Money:
        """Compute the processing fee for a charge of ``amount``."""
        tier = self._tier_for(amount)
        percentage = amount.to_major() * Decimal(tier.basis_points) / Decimal(10000)
        percentage_fee = Money.of(percentage, amount.currency)
        fixed_fee = Money.of_minor(tier.fixed_fee_minor, amount.currency)
        return percentage_fee.plus(fixed_fee)

    def _tier_for(self, amount: Money) -> FeeTier:
        """Select the highest-threshold tier that the amount qualifies for."""
        selected = self._tiers[0]
        for tier in self._tiers:
            if amount.amount_minor > tier.threshold_minor:
                selected = tier
        return selected
