import unittest
from decimal import Decimal

from paylite.fx import ExchangeRate, FxConverter
from paylite.money import Currency, Money


class FxConverterTest(unittest.TestCase):
    def converter(self):
        return FxConverter([ExchangeRate(Currency.USD, Currency.EUR, Decimal("0.91"))])

    def test_converts_using_the_direct_rate(self):
        result = self.converter().convert(Money.of("100.00", Currency.USD), Currency.EUR)
        self.assertEqual(Money.of_minor(9100, Currency.EUR), result)

    def test_converts_using_the_inverse_rate(self):
        # 100 EUR / 0.91 = 109.8901... -> 109.89 USD
        result = self.converter().convert(Money.of("100.00", Currency.EUR), Currency.USD)
        self.assertEqual(Money.of_minor(10989, Currency.USD), result)


if __name__ == "__main__":
    unittest.main()
