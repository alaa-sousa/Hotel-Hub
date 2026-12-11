package payment;

import model.Money;

public interface PaymentGateway {

    String name();

    String charge(String reference, Money amount);

    void refund(String transactionId, Money amount);
}
