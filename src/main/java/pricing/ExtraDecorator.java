package pricing;

import model.Booking;
import model.Money;

public abstract class ExtraDecorator implements PriceCalculator {

    private final PriceCalculator wrapped;

    protected ExtraDecorator(PriceCalculator wrapped) {
        this.wrapped = wrapped;
    }

    @Override
    public Money calculate(Booking booking) {
        return wrapped.calculate(booking).add(extraCharge(booking));
    }

    protected abstract Money extraCharge(Booking booking);
}
