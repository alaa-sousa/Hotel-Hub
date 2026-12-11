package pricing;

import java.math.BigDecimal;
import java.time.Month;
import java.util.EnumMap;
import java.util.Map;
import java.util.Set;

import model.Booking;
import model.MembershipLevel;

public class StandardPricingPolicy implements PricingPolicy {

    private static final Set<Month> SUMMER_MONTHS = Set.of(Month.JULY, Month.AUGUST);
    private static final BigDecimal SUMMER_FACTOR = new BigDecimal("1.20");

    private static final int LONG_STAY_NIGHTS = 7;
    private static final BigDecimal LONG_STAY_FACTOR = new BigDecimal("0.90");

    private static final Map<MembershipLevel, BigDecimal> MEMBERSHIP_FACTOR = new EnumMap<>(Map.of(
            MembershipLevel.REGULAR, BigDecimal.ONE,
            MembershipLevel.SILVER, new BigDecimal("0.95"),
            MembershipLevel.GOLD, new BigDecimal("0.90")));

    @Override
    public String name() {
        return "Standard";
    }

    @Override
    public BigDecimal adjust(BigDecimal subtotal, Booking booking) {
        BigDecimal amount = subtotal;
        if (SUMMER_MONTHS.contains(booking.getDates().getCheckIn().getMonth())) {
            amount = amount.multiply(SUMMER_FACTOR);
        }
        if (booking.getNights() >= LONG_STAY_NIGHTS) {
            amount = amount.multiply(LONG_STAY_FACTOR);
        }
        amount = amount.multiply(MEMBERSHIP_FACTOR.get(booking.getGuest().getMembership()));
        return amount;
    }
}
