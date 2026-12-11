package pricing;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Adds a tax percentage (e.g. 16 = 16% tax). */
public class TaxDecorator extends PriceDecorator {

    private final BigDecimal percent;

    public TaxDecorator(PriceComponent wrapped, double percent) {
        super(wrapped);
        this.percent = BigDecimal.valueOf(percent);
    }

    @Override
    public BigDecimal getPrice() {
        BigDecimal base = super.getPrice();
        BigDecimal tax = base.multiply(percent).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        return base.add(tax);
    }

    @Override
    public String getDescription() { return super.getDescription() + " + " + percent + "% tax"; }
}
