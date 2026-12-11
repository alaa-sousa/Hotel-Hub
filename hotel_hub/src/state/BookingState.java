package state;

import exception.InvalidStateTransitionException;
import model.Booking;
import model.BookingStatus;
import java.time.LocalDate;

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
		throw reject("mark no show");
	}
	
	private InvalidStateTransitionException reject(String action) {
		return new InvalidStateTransitionException(status().name(), action);
	}
}
