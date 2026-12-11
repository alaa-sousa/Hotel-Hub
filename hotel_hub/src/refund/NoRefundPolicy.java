package refund;

import java.math.BigDecimal;
import java.time.LocalDate;

public class NoRefundPolicy implements RefundPolicy {
    @Override public String getName() { return "No refund"; }

    @Override
    public BigDecimal calculateRefund(BigDecimal paidAmount, LocalDate cancelDate, LocalDate checkInDate) {
        return BigDecimal.ZERO;
    }
}
