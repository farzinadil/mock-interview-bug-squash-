"""A single-currency account with a running balance."""

from __future__ import annotations

from .money import Currency, Money


class InsufficientFundsError(Exception):
    """Raised when a debit would overdraw an account."""

    def __init__(self, account_id: str, balance: Money, attempted: Money) -> None:
        super().__init__(
            f"Account {account_id} has balance {balance} "
            f"but a debit of {attempted} was attempted"
        )


class Account:
    """Credits increase the balance; debits decrease it and are rejected if
    they would overdraw.
    """

    def __init__(self, account_id: str, currency: Currency) -> None:
        self.id = account_id
        self.currency = currency
        self._balance = Money.zero(currency)

    @property
    def balance(self) -> Money:
        return self._balance

    def credit(self, amount: Money) -> None:
        self._require_positive(amount)
        self._balance = self._balance.plus(amount)

    def debit(self, amount: Money) -> None:
        self._require_positive(amount)
        if amount.is_greater_than(self._balance):
            raise InsufficientFundsError(self.id, self._balance, amount)
        self._balance = self._balance.minus(amount)

    @staticmethod
    def _require_positive(amount: Money) -> None:
        if not amount.is_positive():
            raise ValueError(f"Amount must be positive, was {amount}")
