package pricing;

import java.math.BigDecimal;

import model.Booking;

public class RamadanOfferPolicy implements PricingPolicy {

    private static final BigDecimal FACTOR = new BigDecimal("0.85");

    @Override
    public String name() {
        return "Ramadan Offer";
    }

    @Override
    public BigDecimal adjust(BigDecimal subtotal, Booking booking) {
        return subtotal.multiply(FACTOR);
    }
}
