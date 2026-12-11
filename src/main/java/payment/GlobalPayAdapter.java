package payment;

import com.thirdparty.GlobalPayGateway;
import com.thirdparty.GlobalPayGateway.GlobalPayException;

import exception.PaymentDeclinedException;
import exception.RefundFailedException;
import model.Money;

public class GlobalPayAdapter implements PaymentGateway {

    private final GlobalPayGateway gateway;
    private final String apiToken;
    private final String currency;

    public GlobalPayAdapter(GlobalPayGateway gateway, String apiToken, String currency) {
        this.gateway = gateway;
        this.apiToken = apiToken;
        this.currency = currency;
    }

    @Override
    public String name() {
        return "GlobalPay";
    }

    @Override
    public String charge(String reference, Money amount) {
        try {
            return gateway.charge(apiToken, amount.getAmount(), currency, reference);
        } catch (GlobalPayException e) {
            throw new PaymentDeclinedException("GlobalPay declined the payment of " + amount
                    + " (" + e.getMessage() + "; GlobalPay limit is 3,000.00).");
        }
    }

    @Override
    public void refund(String transactionId, Money amount) {
        try {
            gateway.refund(apiToken, transactionId, amount.getAmount());
        } catch (GlobalPayException e) {
            throw new RefundFailedException("GlobalPay refused the refund of " + amount + " (" + e.getMessage() + ").");
        }
    }
}
