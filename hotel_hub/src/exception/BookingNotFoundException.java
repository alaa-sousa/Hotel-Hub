package exception;

public class BookingNotFoundException extends RuntimeException {
    public BookingNotFoundException(String bookingId) {
        super("Booking #" + bookingId + " was not found.");
    }
}
