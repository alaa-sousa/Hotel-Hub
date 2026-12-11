package payment;

import java.util.Map;

import com.thirdparty.PayFastClient;

import exception.PaymentDeclinedException;
import exception.RefundFailedException;
import model.Money;

public class PayFastAdapter implements PaymentGateway {

    private static final int SUCCESS = 0;
    private static final Map<Integer, String> ERRORS = Map.of(
            402, "invalid amount",
            451, "amount is above the PayFast transaction limit (5,000.00)");

    private final PayFastClient client;
    private final String merchantKey;
    private final String currency;
    private int nextTransaction = 1;

    public PayFastAdapter(PayFastClient client, String merchantKey, String currency) {
        this.client = client;
        this.merchantKey = merchantKey;
        this.currency = currency;
    }

    @Override
    public String name() {
        return "PayFast";
    }

    @Override
    public String charge(String reference, Money amount) {
        int code = client.makeTxn(merchantKey, toCents(amount), currency);
        if (code != SUCCESS) {
            throw new PaymentDeclinedException("PayFast declined the payment of " + amount + ": " + describe(code) + ".");
        }
        String transactionId = "PF-" + reference + "-" + nextTransaction;
        nextTransaction++;
        return transactionId;
    }

    @Override
    public void refund(String transactionId, Money amount) {
        int code = client.reverseTxn(merchantKey, toCents(amount));
        if (code != SUCCESS) {
            throw new RefundFailedException("PayFast refused the refund of " + amount + ": " + describe(code) + ".");
        }
    }

    private long toCents(Money amount) {
        return amount.getAmount().movePointRight(2).longValueExact();
    }

    private String describe(int code) {
        return ERRORS.getOrDefault(code, "error code " + code);
    }
}
