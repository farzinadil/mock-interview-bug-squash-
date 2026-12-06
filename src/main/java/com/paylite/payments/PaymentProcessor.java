package com.paylite.payments;

import com.paylite.account.Account;
import com.paylite.fees.FeeSchedule;
import com.paylite.idempotency.IdempotencyKey;
import com.paylite.idempotency.IdempotencyStore;
import com.paylite.ledger.TransactionEntry;
import com.paylite.ledger.TransactionLog;
import com.paylite.ledger.TransactionType;
import com.paylite.money.Money;

import java.time.Clock;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Orchestrates charging and refunding payments: computes fees, moves money
 * between the merchant and platform accounts, records ledger entries, and
 * enforces idempotency so retried requests do not double-charge.
 */
public final class PaymentProcessor {

    private final FeeSchedule feeSchedule;
    private final IdempotencyStore idempotencyStore;
    private final TransactionLog ledger;
    private final Account merchantAccount;
    private final Account platformAccount;
    private final Clock clock;

    private final Map<String, Charge> chargesById = new HashMap<>();
    private final AtomicLong chargeSequence = new AtomicLong();
    private final AtomicLong refundSequence = new AtomicLong();

    public PaymentProcessor(FeeSchedule feeSchedule,
                            IdempotencyStore idempotencyStore,
                            TransactionLog ledger,
                            Account merchantAccount,
                            Account platformAccount,
                            Clock clock) {
        this.feeSchedule = feeSchedule;
        this.idempotencyStore = idempotencyStore;
        this.ledger = ledger;
        this.merchantAccount = merchantAccount;
        this.platformAccount = platformAccount;
        this.clock = clock;
    }

    /**
     * Charges the customer the requested amount. If a charge already exists for
     * the request's idempotency key, that charge is returned unchanged.
     */
    public Charge charge(PaymentRequest request) {
        IdempotencyKey key = request.idempotencyKey();
        Optional<Charge> replay = idempotencyStore.find(key);
        if (replay.isPresent()) {
            return replay.get();
        }

        Money amount = request.amount();
        Money fee = feeSchedule.feeFor(amount);
        Charge charge = new Charge(nextChargeId(), amount, fee);

        merchantAccount.credit(charge.net());
        platformAccount.credit(fee);
        ledger.record(entry(TransactionType.CHARGE, amount));
        ledger.record(entry(TransactionType.FEE, fee));

        chargesById.put(charge.id(), charge);
        idempotencyStore.save(key, charge);
        return charge;
    }

    /**
     * Refunds {@code amount} against an existing charge. A charge may be
     * refunded in several parts, but the total refunded can never exceed the
     * original charge amount.
     */
    public Refund refund(String chargeId, Money amount) {
        Charge charge = chargesById.get(chargeId);
        if (charge == null) {
            throw new IllegalArgumentException("Unknown charge: " + chargeId);
        }
        if (amount.isGreaterThan(charge.amount())) {
            throw new IllegalArgumentException(
                    "Refund of " + amount + " exceeds remaining " + charge.remaining()
                            + " on charge " + chargeId);
        }

        Refund refund = new Refund(nextRefundId(), chargeId, amount, clock.instant());
        charge.addRefund(refund);

        merchantAccount.debit(amount);
        ledger.record(entry(TransactionType.REFUND, amount.negate()));
        return refund;
    }

    private TransactionEntry entry(TransactionType type, Money amount) {
        return new TransactionEntry("txn_" + ledger.getEntries().size(), type, amount, clock.instant());
    }

    private String nextChargeId() {
        return "ch_" + chargeSequence.incrementAndGet();
    }

    private String nextRefundId() {
        return "re_" + refundSequence.incrementAndGet();
    }
}
