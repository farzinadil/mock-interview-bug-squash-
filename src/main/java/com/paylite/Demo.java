package com.paylite;

import com.paylite.account.Account;
import com.paylite.fees.FeeSchedule;
import com.paylite.fees.FeeTier;
import com.paylite.fx.ExchangeRate;
import com.paylite.fx.FxConverter;
import com.paylite.idempotency.IdempotencyKey;
import com.paylite.idempotency.IdempotencyStore;
import com.paylite.ledger.TransactionLog;
import com.paylite.money.Currency;
import com.paylite.money.Money;
import com.paylite.payments.Charge;
import com.paylite.payments.PaymentProcessor;
import com.paylite.payments.PaymentRequest;

import java.math.BigDecimal;
import java.time.Clock;
import java.util.List;

/**
 * A small end-to-end walkthrough of the library. Run it with:
 *
 * <pre>mvn -q compile exec:java  (or run this main from your IDE)</pre>
 *
 * It is handy for watching behaviour by hand, separate from the test suite.
 */
public final class Demo {

    public static void main(String[] args) {
        FeeSchedule feeSchedule = new FeeSchedule(List.of(
                new FeeTier(0, 290, 30),         // 2.9% + 30c
                new FeeTier(100_00, 250, 30),    // 2.5% + 30c above $100
                new FeeTier(1_000_00, 210, 0))); // 2.1% above $1,000

        IdempotencyStore idempotencyStore = new IdempotencyStore();
        TransactionLog ledger = new TransactionLog();
        Account merchant = new Account("acct_merchant", Currency.USD);
        Account platform = new Account("acct_platform", Currency.USD);

        PaymentProcessor processor = new PaymentProcessor(
                feeSchedule, idempotencyStore, ledger, merchant, platform, Clock.systemUTC());

        IdempotencyKey key = new IdempotencyKey("merchant_42", "order-1001");
        PaymentRequest request = new PaymentRequest(Money.of(new BigDecimal("40.00"), Currency.USD), key);

        Charge first = processor.charge(request);
        System.out.println("Charged " + first.amount() + " (fee " + first.fee() + ", net " + first.net() + ")");

        Charge replay = processor.charge(request);
        System.out.println("Replay returned same charge? " + (first.id().equals(replay.id())));
        System.out.println("Ledger entries after charge + replay: " + ledger.getEntries().size());

        System.out.println();
        System.out.println("--- FX ---");
        FxConverter fx = new FxConverter(List.of(
                new ExchangeRate(Currency.USD, Currency.EUR, new BigDecimal("0.91"))));
        Money usd = Money.of(new BigDecimal("100.00"), Currency.USD);
        System.out.println("USD->EUR: " + fx.convert(usd, Currency.EUR));
        try {
            Money eur = Money.of(new BigDecimal("100.00"), Currency.EUR);
            System.out.println("EUR->USD: " + fx.convert(eur, Currency.USD));
        } catch (RuntimeException e) {
            System.out.println("EUR->USD failed:");
            e.printStackTrace(System.out);
        }
    }

    private Demo() {
    }
}
