package pricing;

import java.math.BigDecimal;
import java.util.Objects;

import model.Booking;
import model.Money;

public class PricingService {

    private static final BigDecimal VAT = new BigDecimal("1.16");

    private PricingPolicy activePolicy;

    public PricingService(PricingPolicy initialPolicy) {
        this.activePolicy = Objects.requireNonNull(initialPolicy, "initialPolicy");
    }

    public void setPolicy(PricingPolicy policy) {
        this.activePolicy = Objects.requireNonNull(policy, "policy");
    }

    public PricingPolicy getPolicy() {
        return activePolicy;
    }

    public Money priceFor(Booking booking) {
        BigDecimal subtotal = calculatorFor(booking).calculate(booking).getAmount();
        BigDecimal adjusted = activePolicy.adjust(subtotal, booking);
        BigDecimal withVat = adjusted.multiply(VAT);
        return Money.of(withVat);
    }

    private PriceCalculator calculatorFor(Booking booking) {
        PriceCalculator calculator = new RoomChargeCalculator();
        if (booking.hasExtraBed()) {
            calculator = new ExtraBedDecorator(calculator);
        }
        if (booking.hasAirportPickup()) {
            calculator = new AirportPickupDecorator(calculator);
        }
        if (booking.hasLateCheckout()) {
            calculator = new LateCheckoutDecorator(calculator);
        }
        return calculator;
    }
}
