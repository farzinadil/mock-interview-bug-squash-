package com.paylite.idempotency;

import java.util.Objects;

/**
 * Identifies a unique payment attempt. Two requests from the same merchant
 * carrying the same client-supplied request id are considered the same attempt,
 * so that retries do not create duplicate charges.
 */
public final class IdempotencyKey {

    private final String merchantId;
    private final String requestId;

    public IdempotencyKey(String merchantId, String requestId) {
        this.merchantId = Objects.requireNonNull(merchantId, "merchantId");
        this.requestId = Objects.requireNonNull(requestId, "requestId");
    }

    public String merchantId() {
        return merchantId;
    }

    public String requestId() {
        return requestId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof IdempotencyKey)) {
            return false;
        }
        IdempotencyKey other = (IdempotencyKey) o;
        return merchantId.equals(other.merchantId) && requestId.equals(other.requestId);
    }

    @Override
    public String toString() {
        return merchantId + "/" + requestId;
    }
}
