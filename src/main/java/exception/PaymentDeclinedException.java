package exception;

public class PaymentDeclinedException extends HotelException {
    public PaymentDeclinedException(String message) {
        super(message);
    }
}
