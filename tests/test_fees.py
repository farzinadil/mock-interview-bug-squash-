import unittest

from paylite.fees import FeeSchedule, FeeTier
from paylite.money import Currency, Money


class FeeScheduleTest(unittest.TestCase):
    def schedule(self):
        return FeeSchedule([
            FeeTier(0, 290, 30),        # 2.9% + 30c
            FeeTier(100_00, 250, 30),   # 2.5% + 30c at/above $100
            FeeTier(1_000_00, 210, 0),  # 2.1% at/above $1,000
        ])

    def test_uses_base_tier_below_first_threshold(self):
        # $50 -> 2.9% + 30c = 1.45 + 0.30 = 1.75
        self.assertEqual(Money.of_minor(175, Currency.USD),
                         self.schedule().fee_for(Money.of("50.00", Currency.USD)))

    def test_uses_higher_tier_exactly_at_its_threshold(self):
        # $100 is exactly the second tier's threshold, so it should price at
        # 2.5% + 30c = 2.80, NOT the base tier's 2.9% + 30c = 3.20.
        self.assertEqual(Money.of_minor(280, Currency.USD),
                         self.schedule().fee_for(Money.of("100.00", Currency.USD)))

    def test_uses_middle_tier_above_its_threshold(self):
        # $500 -> 2.5% + 30c = 12.50 + 0.30 = 12.80
        self.assertEqual(Money.of_minor(1280, Currency.USD),
                         self.schedule().fee_for(Money.of("500.00", Currency.USD)))


if __name__ == "__main__":
    unittest.main()
