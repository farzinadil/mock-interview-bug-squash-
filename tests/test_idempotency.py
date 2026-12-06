import unittest

from paylite.idempotency import IdempotencyKey, IdempotencyStore
from paylite.money import Currency, Money
from paylite.payments import Charge


def sample_charge() -> Charge:
    return Charge("ch_1", Money.of_minor(1000, Currency.USD), Money.of_minor(59, Currency.USD))


class IdempotencyStoreTest(unittest.TestCase):
    def test_equal_keys_are_value_equal(self):
        a = IdempotencyKey("merchant_1", "req_1")
        b = IdempotencyKey("merchant_1", "req_1")
        self.assertEqual(a, b)

    def test_finds_a_charge_by_an_equivalent_key(self):
        store = IdempotencyStore()
        store.save(IdempotencyKey("merchant_1", "req_1"), sample_charge())

        # A freshly constructed but equal key must find the stored charge.
        found = store.find(IdempotencyKey("merchant_1", "req_1"))
        self.assertIsNotNone(found, "expected to find the charge saved under an equal key")
        self.assertEqual("ch_1", found.id)

    def test_does_not_find_missing_keys(self):
        store = IdempotencyStore()
        store.save(IdempotencyKey("merchant_1", "req_1"), sample_charge())
        self.assertIsNone(store.find(IdempotencyKey("merchant_1", "req_2")))


if __name__ == "__main__":
    unittest.main()
