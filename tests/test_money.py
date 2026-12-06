import unittest

from paylite.money import Currency, MismatchedCurrencyError, Money


class MoneyTest(unittest.TestCase):
    def test_adds_amounts_in_the_same_currency(self):
        total = Money.of_minor(1000, Currency.USD).plus(Money.of_minor(250, Currency.USD))
        self.assertEqual(Money.of_minor(1250, Currency.USD), total)

    def test_subtracts_amounts_in_the_same_currency(self):
        diff = Money.of_minor(1000, Currency.USD).minus(Money.of_minor(250, Currency.USD))
        self.assertEqual(Money.of_minor(750, Currency.USD), diff)

    def test_rejects_arithmetic_across_currencies(self):
        with self.assertRaises(MismatchedCurrencyError):
            Money.of_minor(100, Currency.USD).plus(Money.of_minor(100, Currency.EUR))

    def test_converts_whole_major_amounts_exactly(self):
        self.assertEqual(Money.of_minor(1999, Currency.USD), Money.of("19.99", Currency.USD))

    def test_rounds_half_cent_up_to_nearest_minor_unit(self):
        # 2.005 USD -> 200.5 cents -> rounds to 201 cents.
        self.assertEqual(Money.of_minor(201, Currency.USD), Money.of("2.005", Currency.USD))

    def test_rounds_half_up_for_zero_decimal_currencies(self):
        # JPY has no minor unit, so 150.5 yen rounds to 151.
        self.assertEqual(Money.of_minor(151, Currency.JPY), Money.of("150.5", Currency.JPY))

    def test_compares_amounts(self):
        self.assertTrue(Money.of_minor(500, Currency.USD).is_greater_than(Money.of_minor(499, Currency.USD)))
        self.assertTrue(Money.of_minor(500, Currency.USD).is_greater_than_or_equal(Money.of_minor(500, Currency.USD)))


if __name__ == "__main__":
    unittest.main()
