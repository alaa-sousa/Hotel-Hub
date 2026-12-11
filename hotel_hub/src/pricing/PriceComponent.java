package pricing;

import java.math.BigDecimal;

/** DECORATOR pattern: common interface for the base price and all its decorators. */
public interface PriceComponent {
    BigDecimal getPrice();
    String getDescription();
}
