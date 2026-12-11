package refund;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

/** Refunds a fixed percentage (default 50%). */
public class PartialRefundPolicy implements RefundPolicy {

    private final BigDecimal percent;

    public PartialRefundPolicy() { this(50); }

    public PartialRefundPolicy(double percent) { this.percent = BigDecimal.valueOf(percent); }

    @Override public String getName() { return percent + "% refund"; }

    @Override
    public BigDecimal calculateRefund(BigDecimal paidAmount, LocalDate cancelDate, LocalDate checkInDate) {
        return paidAmount.multiply(percent).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }
}
