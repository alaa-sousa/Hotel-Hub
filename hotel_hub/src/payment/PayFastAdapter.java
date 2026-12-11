package payment;

import com.thirdparty.PayFastClient;
import java.math.BigDecimal;
import java.math.RoundingMode;

/** ADAPTER: adapts PayFastClient (cents + int error codes) to PaymentStrategy. */
public class PayFastAdapter implements PaymentStrategy {

    private final PayFastClient client;
    private final String merchantKey;
    private final String currency;

    public PayFastAdapter() {
        this(new PayFastClient(), "demo-merchant-key", "USD");
    }

    public PayFastAdapter(PayFastClient client, String merchantKey, String currency) {
        this.client = client;
        this.merchantKey = merchantKey;
        this.currency = currency;
    }

    @Override
    public String getName() { return "PayFast"; }

    /** PayFast works with cents (long); we use BigDecimal. */
    private long toCents(BigDecimal amount) {
        return amount.setScale(2, RoundingMode.HALF_UP).movePointRight(2).longValueExact();
    }

    private String describe(int code) {
        return switch (code) {
            case 402 -> "invalid amount";
            case 451 -> "amount above PayFast limit";
            default -> "error code " + code;
        };
    }

    @Override
    public PaymentResult pay(String account, BigDecimal amount) {
        int code = client.makeTxn(merchantKey, toCents(amount), currency);
        if (code == 0) {
            // PayFast does not return a transaction id, so we generate our own
            return PaymentResult.ok("PF-" + System.nanoTime(), "Paid via PayFast: " + amount + " " + currency);
        }
        return PaymentResult.failed("PayFast declined: " + describe(code));
    }

    @Override
    public PaymentResult refund(String transactionId, BigDecimal amount) {
        int code = client.reverseTxn(merchantKey, toCents(amount));
        if (code == 0) {
            return PaymentResult.ok(transactionId, "Refunded via PayFast: " + amount);
        }
        return PaymentResult.failed("PayFast refund failed: " + describe(code));
    }
}