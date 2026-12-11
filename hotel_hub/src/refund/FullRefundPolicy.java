package refund;

import java.math.BigDecimal;
import java.time.LocalDate;

public class FullRefundPolicy implements RefundPolicy {
    @Override public String getName() { return "Full refund"; }

    @Override
    public BigDecimal calculateRefund(BigDecimal paidAmount, LocalDate cancelDate, LocalDate checkInDate) {
        return paidAmount;
    }
}
