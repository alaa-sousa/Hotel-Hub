package pricing;

import java.math.BigDecimal;

/** Base decorator: wraps another PriceComponent. */
public abstract class PriceDecorator implements PriceComponent {

    protected final PriceComponent wrapped;

    protected PriceDecorator(PriceComponent wrapped) {
        this.wrapped = wrapped;
    }

    @Override
    public BigDecimal getPrice() { return wrapped.getPrice(); }

    @Override
    public String getDescription() { return wrapped.getDescription(); }
}
