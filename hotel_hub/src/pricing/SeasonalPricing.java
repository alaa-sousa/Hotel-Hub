package pricing;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Month;

/** +30% per night during high season (June to August). */
public class SeasonalPricing implements PricingStrategy {

    private static final BigDecimal HIGH_SEASON_MULTIPLIER = new BigDecimal("1.30");

    @Override
    public String getName() { return "Seasonal"; }

    @Override
    public BigDecimal calculate(BigDecimal pricePerNight, LocalDate checkIn, LocalDate checkOut) {
        if (!checkOut.isAfter(checkIn)) throw new IllegalArgumentException("Check-out must be after check-in");
        BigDecimal total = BigDecimal.ZERO;
        for (LocalDate d = checkIn; d.isBefore(checkOut); d = d.plusDays(1)) {
            Month m = d.getMonth();
            boolean high = m == Month.JUNE || m == Month.JULY || m == Month.AUGUST;
            total = total.add(high ? pricePerNight.multiply(HIGH_SEASON_MULTIPLIER) : pricePerNight);
        }
        return total;
    }
}
