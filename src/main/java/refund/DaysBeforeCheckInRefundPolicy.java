package refund;

import java.math.BigDecimal;

import model.Money;

public class DaysBeforeCheckInRefundPolicy implements RefundPolicy {

    private static final int FULL_REFUND_DAYS = 7;
    private static final int HALF_REFUND_DAYS = 2;
    private static final BigDecimal HALF = new BigDecimal("0.50");

    @Override
    public String name() {
        return "Days before check-in";
    }

    @Override
    public Money refundFor(Money paidAmount, long daysBeforeCheckIn) {
        if (daysBeforeCheckIn >= FULL_REFUND_DAYS) {
            return paidAmount;
        }
        if (daysBeforeCheckIn >= HALF_REFUND_DAYS) {
            return paidAmount.times(HALF);
        }
        return Money.ZERO;
    }
}
