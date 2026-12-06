package com.paylite.fees;

/**
 * A single pricing tier. A tier applies to a charge when the charge amount is
 * at least {@code thresholdMinor}. Fees are {@code fixedFeeMinor} plus
 * {@code basisPoints} / 100 percent of the charge.
 *
 * <p>For example, a tier of {@code (threshold=0, bps=290, fixed=30)} charges
 * 2.9% + 30&cent;.
 */
public final class FeeTier {

    private final long thresholdMinor;
    private final int basisPoints;
    private final long fixedFeeMinor;

    public FeeTier(long thresholdMinor, int basisPoints, long fixedFeeMinor) {
        this.thresholdMinor = thresholdMinor;
        this.basisPoints = basisPoints;
        this.fixedFeeMinor = fixedFeeMinor;
    }

    public long thresholdMinor() {
        return thresholdMinor;
    }

    public int basisPoints() {
        return basisPoints;
    }

    public long fixedFeeMinor() {
        return fixedFeeMinor;
    }
}
