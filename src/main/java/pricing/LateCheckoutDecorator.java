package pricing;

import model.Booking;
import model.Money;

public class LateCheckoutDecorator extends ExtraDecorator {

    private static final Money ONCE = Money.of("25");

    public LateCheckoutDecorator(PriceCalculator wrapped) {
        super(wrapped);
    }

    @Override
    protected Money extraCharge(Booking booking) {
        return ONCE;
    }
}
