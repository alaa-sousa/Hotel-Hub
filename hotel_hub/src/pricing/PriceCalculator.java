package pricing;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

/** Small facade: picks the strategy, then wraps the result with decorators. */
public class PriceCalculator {

    private PricingStrategy strategy;

    public PriceCalculator(PricingStrategy strategy) {
        this.strategy = strategy;
    }

    public void setStrategy(PricingStrategy strategy) { this.strategy = strategy; }

    /** Base price only (strategy applied). */
    public PriceComponent basePrice(BigDecimal pricePerNight, LocalDate checkIn, LocalDate checkOut) {
        BigDecimal total = strategy.calculate(pricePerNight, checkIn, checkOut)
                .setScale(2, RoundingMode.HALF_UP);
        return new BasePrice(total, strategy.getName() + " price");
    }
}
