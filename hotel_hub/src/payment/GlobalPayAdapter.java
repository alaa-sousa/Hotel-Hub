package payment;

import com.thirdparty.GlobalPayGateway;
import java.math.BigDecimal;

/** ADAPTER: adapts GlobalPayGateway to our PaymentStrategy interface. */
public class GlobalPayAdapter implements PaymentStrategy {

    private final GlobalPayGateway gateway;
    private final String apiToken;
    private final String currency;

    public GlobalPayAdapter() {
        this(new GlobalPayGateway(), "demo-api-token", "USD");
    }

    public GlobalPayAdapter(GlobalPayGateway gateway, String apiToken, String currency) {
        this.gateway = gateway;
        this.apiToken = apiToken;
        this.currency = currency;
    }

    @Override
    public String getName() { return "GlobalPay"; }

    /** 'account' is used as the payment reference (e.g. booking id). */
    @Override
    public PaymentResult pay(String account, BigDecimal amount) {
        try {
            String txnId = gateway.charge(apiToken, amount, currency, account);
            return PaymentResult.ok(txnId, "Charged via GlobalPay: " + amount + " " + currency);
        } catch (GlobalPayGateway.GlobalPayException e) {
            return PaymentResult.failed(e.getMessage());
        }
    }

    @Override
    public PaymentResult refund(String transactionId, BigDecimal amount) {
        try {
            gateway.refund(apiToken, transactionId, amount);
            return PaymentResult.ok(transactionId, "Refunded via GlobalPay: " + amount);
        } catch (GlobalPayGateway.GlobalPayException e) {
            return PaymentResult.failed(e.getMessage());
        }
    }
}