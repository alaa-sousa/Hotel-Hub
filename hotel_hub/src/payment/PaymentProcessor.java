package payment;

import java.math.BigDecimal;

/** CONTEXT of the Strategy pattern: uses whichever PaymentStrategy is currently set. */
public class PaymentProcessor {

    private PaymentStrategy strategy;

    public PaymentProcessor(PaymentStrategy strategy) {
        this.strategy = strategy;
    }

    public void setStrategy(PaymentStrategy strategy) {
        this.strategy = strategy;
    }

    public PaymentStrategy getStrategy() {
        return strategy;
    }

    public PaymentResult pay(String account, BigDecimal amount) {
        return strategy.pay(account, amount);
    }

    public PaymentResult refund(String transactionId, BigDecimal amount) {
        return strategy.refund(transactionId, amount);
    }
}
