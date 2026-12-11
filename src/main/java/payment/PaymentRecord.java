package payment;

import model.Money;

public record PaymentRecord(PaymentGateway gateway, String transactionId, Money amount) {
}
