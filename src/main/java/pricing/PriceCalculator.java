package pricing;

import model.Booking;
import model.Money;

public interface PriceCalculator {
    Money calculate(Booking booking);
}
