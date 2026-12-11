package pricing;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;

/** +20% on Friday and Saturday nights. */
public class WeekendPricing implements PricingStrategy {

    private static final BigDecimal WEEKEND_MULTIPLIER = new BigDecimal("1.20");

    @Override
    public String getName() { return "Weekend"; }

    @Override
    public BigDecimal calculate(BigDecimal pricePerNight, LocalDate checkIn, LocalDate checkOut) {
        if (!checkOut.isAfter(checkIn)) throw new IllegalArgumentException("Check-out must be after check-in");
        BigDecimal total = BigDecimal.ZERO;
        for (LocalDate d = checkIn; d.isBefore(checkOut); d = d.plusDays(1)) {
            DayOfWeek day = d.getDayOfWeek();
            boolean weekend = day == DayOfWeek.FRIDAY || day == DayOfWeek.SATURDAY;
            total = total.add(weekend ? pricePerNight.multiply(WEEKEND_MULTIPLIER) : pricePerNight);
        }
        return total;
    }
}
