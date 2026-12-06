package com.paylite.payments;

import com.paylite.account.Account;
import com.paylite.fees.FeeSchedule;
import com.paylite.fees.FeeTier;
import com.paylite.idempotency.IdempotencyKey;
import com.paylite.idempotency.IdempotencyStore;
import com.paylite.ledger.TransactionLog;
import com.paylite.ledger.TransactionType;
import com.paylite.money.Currency;
import com.paylite.money.Money;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PaymentProcessorTest {

    private TransactionLog ledger;
    private Account merchant;
    private PaymentProcessor processor;

    @BeforeEach
    void setUp() {
        FeeSchedule feeSchedule = new FeeSchedule(List.of(new FeeTier(0, 290, 30))); // 2.9% + 30c
        ledger = new TransactionLog();
        merchant = new Account("acct_merchant", Currency.USD);
        // Seed the merchant with prior balance so refunds are never blocked by funds.
        merchant.credit(Money.of(new BigDecimal("10000.00"), Currency.USD));
        Account platform = new Account("acct_platform", Currency.USD);

        processor = new PaymentProcessor(
                feeSchedule, new IdempotencyStore(), ledger, merchant, platform, Clock.systemUTC());
    }

    private PaymentRequest request(String amount, String requestId) {
        return new PaymentRequest(
                Money.of(new BigDecimal(amount), Currency.USD),
                new IdempotencyKey("merchant_1", requestId));
    }

    @Test
    void computesFeeAndNetOnCharge() {
        Charge charge = processor.charge(request("40.00", "order-1"));
        // 2.9% of 40.00 + 0.30 = 1.16 + 0.30 = 1.46
        assertEquals(Money.ofMinor(146, Currency.USD), charge.fee());
        assertEquals(Money.ofMinor(3854, Currency.USD), charge.net());
    }

    @Test
    void retryingTheSameRequestDoesNotDoubleCharge() {
        // A real client retry arrives as a fresh request carrying the same
        // idempotency key, not the identical object.
        Charge first = processor.charge(request("40.00", "order-1"));
        Charge retry = processor.charge(request("40.00", "order-1"));

        assertEquals(first.id(), retry.id(), "a retried request must return the original charge");

        long chargeEntries = ledger.getEntries().stream()
                .filter(e -> e.type() == TransactionType.CHARGE)
                .count();
        assertEquals(1, chargeEntries, "a retried request must not post a second charge to the ledger");
    }

    @Test
    void allowsPartialRefundsUpToTheChargeAmount() {
        Charge charge = processor.charge(request("100.00", "order-1"));

        processor.refund(charge.id(), Money.of(new BigDecimal("30.00"), Currency.USD));
        processor.refund(charge.id(), Money.of(new BigDecimal("30.00"), Currency.USD));

        assertEquals(Money.ofMinor(6000, Currency.USD), charge.refundedAmount());
        assertEquals(Money.ofMinor(4000, Currency.USD), charge.remaining());
        assertEquals(ChargeStatus.PARTIALLY_REFUNDED, charge.status());
    }

    @Test
    void rejectsRefundsThatExceedTheRemainingAmount() {
        Charge charge = processor.charge(request("100.00", "order-1"));

        processor.refund(charge.id(), Money.of(new BigDecimal("60.00"), Currency.USD));

        // Only $40 remains; a second $60 refund must be rejected.
        assertThrows(IllegalArgumentException.class,
                () -> processor.refund(charge.id(), Money.of(new BigDecimal("60.00"), Currency.USD)));

        // ...and the rejected refund must not have mutated the charge.
        assertEquals(Money.ofMinor(6000, Currency.USD), charge.refundedAmount());
        assertEquals(Money.ofMinor(4000, Currency.USD), charge.remaining());
    }

    @Test
    void fullRefundMarksChargeRefunded() {
        Charge charge = processor.charge(request("100.00", "order-1"));

        processor.refund(charge.id(), Money.of(new BigDecimal("100.00"), Currency.USD));

        assertEquals(ChargeStatus.REFUNDED, charge.status());
        assertEquals(Money.zero(Currency.USD), charge.remaining());
    }
}
