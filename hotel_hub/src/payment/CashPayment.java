package payment;

import java.math.BigDecimal;
import java.util.UUID;

/** Pay at the reception desk. */
public class CashPayment implements PaymentStrategy {

    @Override
    public String getName() { return "Cash"; }

    @Override
    public PaymentResult pay(String account, BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) return PaymentResult.failed("Invalid amount");
        return PaymentResult.ok("CASH-" + UUID.randomUUID().toString().substring(0, 8),
                "Cash received: " + amount);
    }

    @Override
    public PaymentResult refund(String transactionId, BigDecimal amount) {
        return PaymentResult.ok("CASH-REF-" + transactionId, "Cash refunded: " + amount);
    }
}
