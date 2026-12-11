package refund;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import payment.PaymentProcessor;
import payment.PaymentResult;

/**
 * Chooses the refund policy from how early the guest cancels, then sends the money
 * back through the payment system.
 *   7+ days before check-in -> full refund
 *   2..6 days               -> 50%
 *   less than 2 days        -> nothing
 */
public class RefundService {

    private final PaymentProcessor paymentProcessor;

    public RefundService(PaymentProcessor paymentProcessor) {
        this.paymentProcessor = paymentProcessor;
    }

    public RefundPolicy choosePolicy(LocalDate cancelDate, LocalDate checkInDate) {
        long daysBefore = ChronoUnit.DAYS.between(cancelDate, checkInDate);
        if (daysBefore >= 7) return new FullRefundPolicy();
        if (daysBefore >= 2) return new PartialRefundPolicy();
        return new NoRefundPolicy();
    }

    public BigDecimal calculateRefund(BigDecimal paidAmount, LocalDate cancelDate, LocalDate checkInDate) {
        return choosePolicy(cancelDate, checkInDate).calculateRefund(paidAmount, cancelDate, checkInDate);
    }

    public PaymentResult refund(String transactionId, BigDecimal paidAmount,
                                LocalDate cancelDate, LocalDate checkInDate) {
        BigDecimal amount = calculateRefund(paidAmount, cancelDate, checkInDate);
        if (amount.signum() == 0) return PaymentResult.failed("No refund allowed by policy");
        return paymentProcessor.refund(transactionId, amount);
    }
}
