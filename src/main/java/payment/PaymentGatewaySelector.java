package payment;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import exception.HotelException;

public class PaymentGatewaySelector {

    private final Map<String, PaymentGateway> gateways = new LinkedHashMap<>();
    private PaymentGateway active;

    public PaymentGatewaySelector(List<PaymentGateway> available, String activeName) {
        for (PaymentGateway gateway : available) {
            gateways.put(key(gateway.name()), gateway);
        }
        switchTo(activeName);
    }

    public void switchTo(String name) {
        PaymentGateway chosen = gateways.get(key(name));
        if (chosen == null) {
            throw new HotelException("Unknown payment provider: " + name + ". Available: " + names());
        }
        active = chosen;
    }

    public PaymentGateway active() {
        return active;
    }

    public List<String> names() {
        List<String> names = new ArrayList<>();
        for (PaymentGateway gateway : gateways.values()) {
            names.add(gateway.name());
        }
        return List.copyOf(names);
    }

    private String key(String name) {
        return name == null ? "" : name.trim().toUpperCase(Locale.ROOT);
    }
}
