package refund;

import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.EnumMap;
import java.util.Map;

import model.Booking;
import model.MembershipLevel;
import model.Money;

public class RefundService {

    private final Map<MembershipLevel, RefundPolicy> specialPolicies;
    private final RefundPolicy defaultPolicy;
    private final Clock clock;

    public RefundService(Map<MembershipLevel, RefundPolicy> specialPolicies, RefundPolicy defaultPolicy, Clock clock) {
        this.specialPolicies = new EnumMap<>(MembershipLevel.class);
        this.specialPolicies.putAll(specialPolicies);
        this.defaultPolicy = defaultPolicy;
        this.clock = clock;
    }

    public RefundPolicy policyFor(Booking booking) {
        return specialPolicies.getOrDefault(booking.getGuest().getMembership(), defaultPolicy);
    }

    public Money calculateRefund(Booking booking, Money paidAmount) {
        long days = ChronoUnit.DAYS.between(LocalDate.now(clock), booking.getDates().getCheckIn());
        return policyFor(booking).refundFor(paidAmount, days);
    }
}
