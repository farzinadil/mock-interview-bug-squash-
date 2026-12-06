"""Charges, refunds, and the processor that orchestrates them."""

from __future__ import annotations

from dataclasses import dataclass
from datetime import datetime, timezone
from enum import Enum, auto
from itertools import count

from .account import Account
from .fees import FeeSchedule
from .idempotency import IdempotencyKey, IdempotencyStore
from .ledger import TransactionEntry, TransactionLog, TransactionType
from .money import Money


class ChargeStatus(Enum):
    SUCCEEDED = auto()
    PARTIALLY_REFUNDED = auto()
    REFUNDED = auto()


@dataclass(frozen=True)
class Refund:
    """An immutable record of money returned against a charge."""

    id: str
    charge_id: str
    amount: Money
    created_at: datetime


class Charge:
    """A completed payment. Tracks the gross amount, the processing fee, and
    any refunds applied against it.
    """

    def __init__(self, charge_id: str, amount: Money, fee: Money) -> None:
        self.id = charge_id
        self.amount = amount
        self.fee = fee
        self._refunds: list[Refund] = []
        self._refunded_amount = Money.zero(amount.currency)
        self.status = ChargeStatus.SUCCEEDED

    @property
    def net(self) -> Money:
        """The net amount settled to the merchant (gross minus fee)."""
        return self.amount.minus(self.fee)

    @property
    def refunded_amount(self) -> Money:
        """Total refunded so far against this charge."""
        return self._refunded_amount

    @property
    def remaining(self) -> Money:
        """The amount still available to refund (gross minus already refunded)."""
        return self.amount.minus(self._refunded_amount)

    @property
    def refunds(self) -> tuple[Refund, ...]:
        return tuple(self._refunds)

    def add_refund(self, refund: Refund) -> None:
        """Record a refund against this charge and advance its status."""
        self._refunds.append(refund)
        self._refunded_amount = self._refunded_amount.plus(refund.amount)
        if self._refunded_amount.is_greater_than_or_equal(self.amount):
            self.status = ChargeStatus.REFUNDED
        else:
            self.status = ChargeStatus.PARTIALLY_REFUNDED


@dataclass(frozen=True)
class PaymentRequest:
    """A request to charge a customer a given amount."""

    amount: Money
    idempotency_key: IdempotencyKey


class PaymentProcessor:
    """Orchestrates charging and refunding: computes fees, moves money between
    the merchant and platform accounts, records ledger entries, and enforces
    idempotency so retried requests do not double-charge.
    """

    def __init__(
        self,
        fee_schedule: FeeSchedule,
        idempotency_store: IdempotencyStore,
        ledger: TransactionLog,
        merchant_account: Account,
        platform_account: Account,
        now=lambda: datetime.now(timezone.utc),
    ) -> None:
        self._fee_schedule = fee_schedule
        self._idempotency_store = idempotency_store
        self._ledger = ledger
        self._merchant_account = merchant_account
        self._platform_account = platform_account
        self._now = now
        self._charges_by_id: dict[str, Charge] = {}
        self._charge_ids = count(1)
        self._refund_ids = count(1)

    def charge(self, request: PaymentRequest) -> Charge:
        """Charge the customer. If a charge already exists for the request's
        idempotency key, that charge is returned unchanged.
        """
        replay = self._idempotency_store.find(request.idempotency_key)
        if replay is not None:
            return replay

        amount = request.amount
        fee = self._fee_schedule.fee_for(amount)
        charge = Charge(f"ch_{next(self._charge_ids)}", amount, fee)

        self._merchant_account.credit(charge.net)
        self._platform_account.credit(fee)
        self._record(TransactionType.CHARGE, amount)
        self._record(TransactionType.FEE, fee)

        self._charges_by_id[charge.id] = charge
        self._idempotency_store.save(request.idempotency_key, charge)
        return charge

    def refund(self, charge_id: str, amount: Money) -> Refund:
        """Refund ``amount`` against an existing charge. A charge may be
        refunded in several parts, but the total refunded can never exceed the
        original charge amount.
        """
        charge = self._charges_by_id.get(charge_id)
        if charge is None:
            raise ValueError(f"Unknown charge: {charge_id}")
        if amount.is_greater_than(charge.amount):
            raise ValueError(
                f"Refund of {amount} exceeds remaining {charge.remaining} "
                f"on charge {charge_id}"
            )

        refund = Refund(f"re_{next(self._refund_ids)}", charge_id, amount, self._now())
        charge.add_refund(refund)

        self._merchant_account.debit(amount)
        self._record(TransactionType.REFUND, amount.negate())
        return refund

    def _record(self, type: TransactionType, amount: Money) -> None:
        entry = TransactionEntry(
            f"txn_{len(self._ledger.get_entries())}", type, amount, self._now()
        )
        self._ledger.record(entry)
