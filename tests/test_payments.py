import unittest

from paylite.account import Account
from paylite.fees import FeeSchedule, FeeTier
from paylite.idempotency import IdempotencyKey, IdempotencyStore
from paylite.ledger import TransactionLog, TransactionType
from paylite.money import Currency, Money
from paylite.payments import ChargeStatus, PaymentProcessor, PaymentRequest


class PaymentProcessorTest(unittest.TestCase):
    def setUp(self):
        fee_schedule = FeeSchedule([FeeTier(0, 290, 30)])  # 2.9% + 30c
        self.ledger = TransactionLog()
        self.merchant = Account("acct_merchant", Currency.USD)
        # Seed the merchant with prior balance so refunds are never blocked by funds.
        self.merchant.credit(Money.of("10000.00", Currency.USD))
        platform = Account("acct_platform", Currency.USD)
        self.processor = PaymentProcessor(
            fee_schedule, IdempotencyStore(), self.ledger, self.merchant, platform
        )

    def request(self, amount, request_id):
        return PaymentRequest(
            Money.of(amount, Currency.USD),
            IdempotencyKey("merchant_1", request_id),
        )

    def test_computes_fee_and_net_on_charge(self):
        charge = self.processor.charge(self.request("40.00", "order-1"))
        # 2.9% of 40.00 + 0.30 = 1.16 + 0.30 = 1.46
        self.assertEqual(Money.of_minor(146, Currency.USD), charge.fee)
        self.assertEqual(Money.of_minor(3854, Currency.USD), charge.net)

    def test_retrying_the_same_request_does_not_double_charge(self):
        # A real client retry arrives as a fresh request carrying the same
        # idempotency key, not the identical object.
        first = self.processor.charge(self.request("40.00", "order-1"))
        retry = self.processor.charge(self.request("40.00", "order-1"))

        self.assertEqual(first.id, retry.id, "a retried request must return the original charge")

        charge_entries = sum(
            1 for e in self.ledger.get_entries() if e.type is TransactionType.CHARGE
        )
        self.assertEqual(1, charge_entries, "a retried request must not post a second charge")

    def test_allows_partial_refunds_up_to_the_charge_amount(self):
        charge = self.processor.charge(self.request("100.00", "order-1"))

        self.processor.refund(charge.id, Money.of("30.00", Currency.USD))
        self.processor.refund(charge.id, Money.of("30.00", Currency.USD))

        self.assertEqual(Money.of_minor(6000, Currency.USD), charge.refunded_amount)
        self.assertEqual(Money.of_minor(4000, Currency.USD), charge.remaining)
        self.assertEqual(ChargeStatus.PARTIALLY_REFUNDED, charge.status)

    def test_rejects_refunds_that_exceed_the_remaining_amount(self):
        charge = self.processor.charge(self.request("100.00", "order-1"))

        self.processor.refund(charge.id, Money.of("60.00", Currency.USD))

        # Only $40 remains; a second $60 refund must be rejected.
        with self.assertRaises(ValueError):
            self.processor.refund(charge.id, Money.of("60.00", Currency.USD))

        # ...and the rejected refund must not have mutated the charge.
        self.assertEqual(Money.of_minor(6000, Currency.USD), charge.refunded_amount)
        self.assertEqual(Money.of_minor(4000, Currency.USD), charge.remaining)

    def test_full_refund_marks_charge_refunded(self):
        charge = self.processor.charge(self.request("100.00", "order-1"))

        self.processor.refund(charge.id, Money.of("100.00", Currency.USD))

        self.assertEqual(ChargeStatus.REFUNDED, charge.status)
        self.assertEqual(Money.zero(Currency.USD), charge.remaining)


if __name__ == "__main__":
    unittest.main()
