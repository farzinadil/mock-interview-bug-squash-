package com.paylite.payments;

import com.paylite.money.Money;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * A completed payment. Tracks the gross amount, the processing fee, and any
 * refunds applied against it.
 */
public final class Charge {

    private final String id;
    private final Money amount;
    private final Money fee;
    private final List<Refund> refunds = new ArrayList<>();
    private Money refundedAmount;
    private ChargeStatus status;

    public Charge(String id, Money amount, Money fee) {
        this.id = Objects.requireNonNull(id, "id");
        this.amount = Objects.requireNonNull(amount, "amount");
        this.fee = Objects.requireNonNull(fee, "fee");
        this.refundedAmount = Money.zero(amount.currency());
        this.status = ChargeStatus.SUCCEEDED;
    }

    public String id() {
        return id;
    }

    /** The gross amount charged to the customer. */
    public Money amount() {
        return amount;
    }

    /** The processing fee retained from the charge. */
    public Money fee() {
        return fee;
    }

    /** The net amount settled to the merchant (gross minus fee). */
    public Money net() {
        return amount.minus(fee);
    }

    /** Total refunded so far against this charge. */
    public Money refundedAmount() {
        return refundedAmount;
    }

    /** The amount still available to refund (gross minus already refunded). */
    public Money remaining() {
        return amount.minus(refundedAmount);
    }

    public ChargeStatus status() {
        return status;
    }

    public List<Refund> refunds() {
        return Collections.unmodifiableList(refunds);
    }

    /** Records a refund against this charge and advances its status. */
    void addRefund(Refund refund) {
        refunds.add(refund);
        refundedAmount = refundedAmount.plus(refund.amount());
        if (refundedAmount.isGreaterThanOrEqual(amount)) {
            status = ChargeStatus.REFUNDED;
        } else {
            status = ChargeStatus.PARTIALLY_REFUNDED;
        }
    }
}
