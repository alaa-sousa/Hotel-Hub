package refund;

import model.Money;

public interface RefundPolicy {

    String name();

    Money refundFor(Money paidAmount, long daysBeforeCheckIn);
}
