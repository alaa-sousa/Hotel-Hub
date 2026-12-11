package payment;

import java.math.BigDecimal;
import java.util.UUID;

/** Simple internal credit card simulation (basic validation only). */
public class CreditCardPayment implements PaymentStrategy {

    @Override
    public String getName() { return "Credit Card"; }

    @Override
    public PaymentResult pay(String cardNumber, BigDecimal amount) {
        if (cardNumber == null || !cardNumber.matches("\\d{16}"))
            return PaymentResult.failed("Card number must be 16 digits");
        if (amount == null || amount.signum() <= 0)
            return PaymentResult.failed("Invalid amount");
        return PaymentResult.ok("CC-" + UUID.randomUUID().toString().substring(0, 8),
                "Card charged: " + amount);
    }

    @Override
    public PaymentResult refund(String transactionId, BigDecimal amount) {
        return PaymentResult.ok("CC-REF-" + transactionId, "Refunded to card: " + amount);
    }
}
