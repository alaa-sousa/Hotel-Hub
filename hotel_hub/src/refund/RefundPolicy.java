package refund;

import java.math.BigDecimal;
import java.time.LocalDate;

/** STRATEGY: how much money goes back to the guest on cancellation. */
public interface RefundPolicy {
    String getName();
    BigDecimal calculateRefund(BigDecimal paidAmount, LocalDate cancelDate, LocalDate checkInDate);
}
