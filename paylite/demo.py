"""A small end-to-end walkthrough of the library.

Run with:  python -m paylite.demo

Handy for watching behaviour by hand, separate from the test suite.
"""

from __future__ import annotations

import traceback
from decimal import Decimal

from .account import Account
from .fees import FeeSchedule, FeeTier
from .fx import ExchangeRate, FxConverter
from .idempotency import IdempotencyKey, IdempotencyStore
from .ledger import TransactionLog
from .money import Currency, Money
from .payments import PaymentProcessor, PaymentRequest


def main() -> None:
    fee_schedule = FeeSchedule([
        FeeTier(0, 290, 30),          # 2.9% + 30c
        FeeTier(100_00, 250, 30),     # 2.5% + 30c at/above $100
        FeeTier(1_000_00, 210, 0),    # 2.1% at/above $1,000
    ])

    ledger = TransactionLog()
    merchant = Account("acct_merchant", Currency.USD)
    platform = Account("acct_platform", Currency.USD)
    processor = PaymentProcessor(
        fee_schedule, IdempotencyStore(), ledger, merchant, platform
    )

    key = IdempotencyKey("merchant_42", "order-1001")
    request = PaymentRequest(Money.of("40.00", Currency.USD), key)

    first = processor.charge(request)
    print(f"Charged {first.amount} (fee {first.fee}, net {first.net})")

    retry = processor.charge(PaymentRequest(Money.of("40.00", Currency.USD), key))
    print(f"Retry returned same charge? {first.id == retry.id}")
    print(f"Ledger entries after charge + retry: {len(ledger.get_entries())}")

    print("\n--- FX ---")
    fx = FxConverter([ExchangeRate(Currency.USD, Currency.EUR, Decimal("0.91"))])
    usd = Money.of("100.00", Currency.USD)
    print(f"USD->EUR: {fx.convert(usd, Currency.EUR)}")
    try:
        eur = Money.of("100.00", Currency.EUR)
        print(f"EUR->USD: {fx.convert(eur, Currency.USD)}")
    except Exception:
        print("EUR->USD failed:")
        traceback.print_exc()


if __name__ == "__main__":
    main()
