package com.paylite.idempotency;

import com.paylite.payments.Charge;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Remembers the {@link Charge} produced for each {@link IdempotencyKey} so that
 * a replayed request returns the original charge instead of creating a new one.
 */
public final class IdempotencyStore {

    private final Map<IdempotencyKey, Charge> charges = new HashMap<>();

    /** Returns the charge previously stored for this key, if any. */
    public Optional<Charge> find(IdempotencyKey key) {
        return Optional.ofNullable(charges.get(key));
    }

    /** Associates a charge with a key for later replay. */
    public void save(IdempotencyKey key, Charge charge) {
        charges.put(key, charge);
    }
}
