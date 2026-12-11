package exception;

public class BookingNotFoundException extends HotelException {
    public BookingNotFoundException(String bookingId) {
        super("Booking " + bookingId + " was not found.");
    }
}
