package refund;

import model.Money;

public class FullRefundPolicy implements RefundPolicy {

    @Override
    public String name() {
        return "Full refund";
    }

    @Override
    public Money refundFor(Money paidAmount, long daysBeforeCheckIn) {
        return paidAmount;
    }
}
