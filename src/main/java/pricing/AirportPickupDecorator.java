package pricing;

import model.Booking;
import model.Money;

public class AirportPickupDecorator extends ExtraDecorator {

    private static final Money ONCE = Money.of("20");

    public AirportPickupDecorator(PriceCalculator wrapped) {
        super(wrapped);
    }

    @Override
    protected Money extraCharge(Booking booking) {
        return ONCE;
    }
}
