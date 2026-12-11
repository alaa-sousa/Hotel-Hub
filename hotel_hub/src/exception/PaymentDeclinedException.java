package exception;

/** Thrown when the payment provider declines. The booking stays PENDING. */
public class PaymentDeclinedException extends RuntimeException {
    public PaymentDeclinedException(String reason) {
        super("Payment declined: " + reason);
    }
}
