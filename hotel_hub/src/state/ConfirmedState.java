package state;

import exception.InvalidStateTransitionException;
import exception.RoomNotAvailableException;
import model.Booking;
import model.BookingStatus;
import java.time.LocalDate;

public class ConfirmedState implements BookingState {
	
	@Override
	public BookingStatus status() {
		return BookingStatus.CONFIRMED;
	}
	
	@Override
    public BookingState checkIn(Booking booking, LocalDate today) {
        LocalDate checkInDate = booking.getDates().getCheckIn();
        if (!today.equals(checkInDate)) {
            throw new InvalidStateTransitionException(
                    "Check-in is only possible on the check-in date (" + checkInDate + ")");
        }
        if (!booking.getRoom().isReadyForCheckedIn()) {
            throw new RoomNotAvailableException("Room " + booking.getRoom().getNumber()
                    + " is not ready for check-in (status: " + booking.getRoom().getStatus() + ")");
        }
        return new CheckedInState();
    }

    @Override public BookingState cancel(Booking booking) { return new CancelledState(); }

    @Override
    public BookingState markNoShow(Booking booking, LocalDate today) {
        if (today.isBefore(booking.getDates().getCheckIn())) {
            throw new InvalidStateTransitionException(
                    "No-show can only be marked on or after the check-in date");
        }
        return new NoShowState();
    }
	
}
