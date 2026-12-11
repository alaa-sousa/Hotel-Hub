package pricing;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class StandardPricing implements PricingStrategy {

    @Override
    public String getName() { return "Standard"; }

    @Override
    public BigDecimal calculate(BigDecimal pricePerNight, LocalDate checkIn, LocalDate checkOut) {
        long nights = ChronoUnit.DAYS.between(checkIn, checkOut);
        if (nights <= 0) throw new IllegalArgumentException("Check-out must be after check-in");
        return pricePerNight.multiply(BigDecimal.valueOf(nights));
    }
}
