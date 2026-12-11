package pricing;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Subtracts a percentage (e.g. 10 = 10% off). */
public class DiscountDecorator extends PriceDecorator {

    private final BigDecimal percent;

    public DiscountDecorator(PriceComponent wrapped, double percent) {
        super(wrapped);
        if (percent < 0 || percent > 100) throw new IllegalArgumentException("percent must be 0..100");
        this.percent = BigDecimal.valueOf(percent);
    }

    @Override
    public BigDecimal getPrice() {
        BigDecimal base = super.getPrice();
        BigDecimal discount = base.multiply(percent).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        return base.subtract(discount);
    }

    @Override
    public String getDescription() { return super.getDescription() + " - " + percent + "% discount"; }
}
