package pricing;

import java.math.BigDecimal;

/** Adds a breakfast fee per night. */
public class BreakfastDecorator extends PriceDecorator {

    private final BigDecimal perNight;
    private final int nights;

    public BreakfastDecorator(PriceComponent wrapped, BigDecimal perNight, int nights) {
        super(wrapped);
        this.perNight = perNight;
        this.nights = nights;
    }

    @Override
    public BigDecimal getPrice() {
        return super.getPrice().add(perNight.multiply(BigDecimal.valueOf(nights)));
    }

    @Override
    public String getDescription() { return super.getDescription() + " + breakfast (" + nights + " nights)"; }
}
