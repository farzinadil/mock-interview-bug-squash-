# paylite

A small, idiomatic Python payments + ledger library. It models money, currency
conversion, tiered processing fees, an append-only ledger, idempotent charges,
and partial refunds.

## The exercise

Several of the tests in this repository are **failing**. Each failure points to
a real bug somewhere in the `paylite/` package. Your job is to find and fix the
bugs so that the whole test suite passes.

Rules of the road:

- **Fix the library, not the tests.** The tests describe the intended
  behaviour. Treat them as the spec.
- You shouldn't need to add new files or change public signatures.
- Narrate your thinking. How you navigate and form hypotheses matters more than
  raw speed.

## Layout

```
paylite/
├── money.py        Money (immutable, minor-unit backed) + Currency
├── fx.py           Currency conversion (FxConverter, ExchangeRate)
├── fees.py         Tiered fee schedule (FeeSchedule, FeeTier)
├── account.py      Account with credit/debit
├── ledger.py       Append-only TransactionLog of entries
├── idempotency.py  IdempotencyKey + IdempotencyStore
├── payments.py     Charge, Refund, PaymentProcessor (the orchestrator)
└── demo.py         A small end-to-end walkthrough
tests/              One test module per package module
```

`PaymentProcessor` is the top of the call hierarchy — charging and refunding
flow down through fees, the ledger, accounts, and idempotency.

## Running

Requires Python 3.10+. **No third-party dependencies** — the suite uses the
standard-library `unittest`.

```bash
python -m unittest discover -s tests          # run the whole suite
python -m unittest tests.test_payments        # run one module
python -m unittest -v discover -s tests        # verbose
```

Prefer `pytest`? It runs the same tests unchanged: `pytest`.

To run the walkthrough by hand:

```bash
python -m paylite.demo
```
