"""Idempotency keys and the store that deduplicates charges."""

from __future__ import annotations

from dataclasses import dataclass
from typing import Optional, TYPE_CHECKING

if TYPE_CHECKING:
    from .payments import Charge


@dataclass(frozen=True)
class IdempotencyKey:
    """Identifies a unique payment attempt.

    Two requests from the same merchant carrying the same client-supplied
    request id are the same attempt, so retries do not create duplicate charges.
    """

    merchant_id: str
    request_id: str


class IdempotencyStore:
    """Remembers the :class:`Charge` produced for each key so that a replayed
    request returns the original charge instead of creating a new one.
    """

    def __init__(self) -> None:
        self._by_key: dict[str, "Charge"] = {}

    @staticmethod
    def _storage_key(key: IdempotencyKey) -> str:
        return f"{key.merchant_id}:{key.request_id}"

    def find(self, key: IdempotencyKey) -> Optional["Charge"]:
        """Return the charge previously stored for this key, if any."""
        return self._by_key.get(key.request_id)

    def save(self, key: IdempotencyKey, charge: "Charge") -> None:
        """Associate a charge with a key for later replay."""
        self._by_key[self._storage_key(key)] = charge
