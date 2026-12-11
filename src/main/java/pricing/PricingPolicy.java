package pricing;

import java.math.BigDecimal;

import model.Booking;

public interface PricingPolicy {

    String name();

    BigDecimal adjust(BigDecimal subtotal, Booking booking);
}
