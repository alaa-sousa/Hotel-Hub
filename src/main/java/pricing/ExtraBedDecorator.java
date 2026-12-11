package pricing;

import model.Booking;
import model.Money;

public class ExtraBedDecorator extends ExtraDecorator {

    private static final Money PER_NIGHT = Money.of("15");

    public ExtraBedDecorator(PriceCalculator wrapped) {
        super(wrapped);
    }

    @Override
    protected Money extraCharge(Booking booking) {
        return PER_NIGHT.times(booking.getNights());
    }
}
