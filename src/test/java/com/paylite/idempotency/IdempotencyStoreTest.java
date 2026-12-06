package com.paylite.idempotency;

import com.paylite.money.Currency;
import com.paylite.money.Money;
import com.paylite.payments.Charge;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IdempotencyStoreTest {

    private Charge sampleCharge() {
        return new Charge("ch_1", Money.ofMinor(1000, Currency.USD), Money.ofMinor(59, Currency.USD));
    }

    @Test
    void equalKeysAreInterchangeable() {
        IdempotencyKey a = new IdempotencyKey("merchant_1", "req_1");
        IdempotencyKey b = new IdempotencyKey("merchant_1", "req_1");

        assertEquals(a, b);
        // Equal objects must report equal hash codes to work as map keys.
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void findsAChargeByAnEquivalentKey() {
        IdempotencyStore store = new IdempotencyStore();
        Charge charge = sampleCharge();

        store.save(new IdempotencyKey("merchant_1", "req_1"), charge);

        // A freshly constructed but equal key must find the stored charge.
        Optional<Charge> found = store.find(new IdempotencyKey("merchant_1", "req_1"));
        assertTrue(found.isPresent(), "expected to find the charge saved under an equal key");
        assertEquals("ch_1", found.get().id());
    }

    @Test
    void doesNotFindMissingKeys() {
        IdempotencyStore store = new IdempotencyStore();
        store.save(new IdempotencyKey("merchant_1", "req_1"), sampleCharge());

        assertTrue(store.find(new IdempotencyKey("merchant_1", "req_2")).isEmpty());
    }
}
