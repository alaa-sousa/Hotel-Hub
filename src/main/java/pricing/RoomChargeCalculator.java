package pricing;

import model.Booking;
import model.Money;

public class RoomChargeCalculator implements PriceCalculator {

    @Override
    public Money calculate(Booking booking) {
        return booking.getRoom().charges(booking.getNights());
    }
}
