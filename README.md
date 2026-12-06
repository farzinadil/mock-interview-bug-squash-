# paylite

A small, idiomatic Java payments + ledger library. It models money, currency
conversion, tiered processing fees, an append-only ledger, idempotent charges,
and partial refunds.

## The exercise

Several of the tests in this repository are **failing**. Each failure points to
a real bug somewhere in the `src/main/java` sources. Your job is to find and fix
the bugs so that the whole test suite passes.

Rules of the road:

- **Fix the source, not the tests.** The tests describe the intended behaviour.
  Treat them as the spec.
- You shouldn't need to add new files or change public method signatures.
- Narrate your thinking. How you navigate and form hypotheses matters more than
  raw speed.

## Layout

```
src/main/java/com/paylite
├── money/        Money (immutable, minor-unit backed) + Currency
├── fx/           Currency conversion (FxConverter, ExchangeRate)
├── fees/         Tiered fee schedule (FeeSchedule, FeeTier)
├── account/      Account with credit/debit
├── ledger/       Append-only TransactionLog of entries
├── idempotency/  IdempotencyKey + IdempotencyStore
├── payments/     Charge, Refund, PaymentProcessor (the orchestrator)
└── Demo.java     A small end-to-end walkthrough with a main()
```

`PaymentProcessor` is the top of the call hierarchy — charging and refunding
flow down through fees, the ledger, accounts, and idempotency.

## Running

Requires JDK 11+ and Maven.

```bash
mvn test              # run the whole suite
mvn -q test -Dtest=PaymentProcessorTest   # run a single test class
```

To run the walkthrough by hand:

```bash
mvn -q compile exec:java -Dexec.mainClass=com.paylite.Demo
```

(or just run `com.paylite.Demo` from your IDE).
