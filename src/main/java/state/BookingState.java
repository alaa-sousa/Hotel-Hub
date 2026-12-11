package state;

import java.time.LocalDate;

import exception.InvalidStateTransitionException;
import model.Booking;
import model.BookingStatus;

public interface BookingState {

    BookingStatus status();

    default BookingState pay(Booking booking) {
        throw reject("pay");
    }

    default BookingState checkIn(Booking booking, LocalDate today) {
        throw reject("check in");
    }

    default BookingState checkOut(Booking booking) {
        throw reject("check out");
    }

    default BookingState cancel(Booking booking) {
        throw reject("cancel");
    }

    default BookingState markNoShow(Booking booking, LocalDate today) {
        throw reject("mark as no-show");
    }

    default boolean blocksRoom() {
        return false;
    }

    default boolean countsAsRevenue() {
        return false;
    }

    private InvalidStateTransitionException reject(String action) {
        return new InvalidStateTransitionException(status().name(), action);
    }
}
