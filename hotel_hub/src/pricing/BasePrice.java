package pricing;

import java.math.BigDecimal;

/** The concrete component being decorated (usually the result of a PricingStrategy). */
public class BasePrice implements PriceComponent {

    private final BigDecimal price;
    private final String description;

    public BasePrice(BigDecimal price, String description) {
        this.price = price;
        this.description = description;
    }

    @Override public BigDecimal getPrice() { return price; }
    @Override public String getDescription() { return description; }
}
