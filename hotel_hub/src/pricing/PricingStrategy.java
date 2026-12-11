package pricing;

import java.math.BigDecimal;
import java.time.LocalDate;

/** STRATEGY: how the room price for a stay is calculated. */
public interface PricingStrategy {
    String getName();
    /** checkOut is exclusive (a stay of 2 nights = checkIn + 2 days). */
    BigDecimal calculate(BigDecimal pricePerNight, LocalDate checkIn, LocalDate checkOut);
}
