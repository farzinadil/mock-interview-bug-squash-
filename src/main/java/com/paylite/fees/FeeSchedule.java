package com.paylite.fees;

import com.paylite.money.Money;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * A tiered fee schedule. Larger charges can qualify for cheaper tiers.
 *
 * <p>The schedule always contains a base tier with threshold 0 so that every
 * charge matches at least one tier.
 */
public final class FeeSchedule {

    private final List<FeeTier> tiers;

    /**
     * @param tiers one or more tiers; must include a tier with threshold 0.
     */
    public FeeSchedule(List<FeeTier> tiers) {
        if (tiers.isEmpty()) {
            throw new IllegalArgumentException("A fee schedule needs at least one tier");
        }
        List<FeeTier> sorted = new ArrayList<>(tiers);
        sorted.sort(Comparator.comparingLong(FeeTier::thresholdMinor));
        if (sorted.get(0).thresholdMinor() != 0) {
            throw new IllegalArgumentException("A fee schedule needs a base tier with threshold 0");
        }
        this.tiers = List.copyOf(sorted);
    }

    /** Computes the processing fee for a charge of {@code amount}. */
    public Money feeFor(Money amount) {
        FeeTier tier = tierFor(amount);
        BigDecimal percentage = amount.toMajor()
                .multiply(BigDecimal.valueOf(tier.basisPoints()))
                .movePointLeft(4);
        Money percentageFee = Money.of(percentage, amount.currency());
        Money fixedFee = Money.ofMinor(tier.fixedFeeMinor(), amount.currency());
        return percentageFee.plus(fixedFee);
    }

    /** Selects the highest-threshold tier that the amount qualifies for. */
    private FeeTier tierFor(Money amount) {
        FeeTier selected = tiers.get(0);
        for (FeeTier tier : tiers) {
            if (amount.amountMinor() > tier.thresholdMinor()) {
                selected = tier;
            }
        }
        return selected;
    }
}
