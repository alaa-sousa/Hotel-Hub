package payment;

import java.math.BigDecimal;

/** STRATEGY pattern: every payment method implements this interface. */
public interface PaymentStrategy {
    String getName();
    PaymentResult pay(String account, BigDecimal amount);
    PaymentResult refund(String transactionId, BigDecimal amount);
}
