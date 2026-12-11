package state;

import java.time.LocalDate;

import exception.InvalidStateTransitionException;
import exception.RoomNotReadyException;
import model.Booking;
import model.BookingStatus;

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
                    "Check-in is only possible on the check-in date (" + checkInDate + "), today is " + today + ".");
        }
        if (!booking.getRoom().isReadyForCheckIn()) {
            throw new RoomNotReadyException(booking.getRoom().getNumber(), booking.getRoom().getStatus().name());
        }
        return new CheckedInState();
    }

    @Override
    public BookingState cancel(Booking booking) {
        return new CancelledState();
    }

    @Override
    public BookingState markNoShow(Booking booking, LocalDate today) {
        if (today.isBefore(booking.getDates().getCheckIn())) {
            throw new InvalidStateTransitionException(
                    "No-show can only be marked on or after the check-in date (" + booking.getDates().getCheckIn() + ").");
        }
        return new NoShowState();
    }

    @Override
    public boolean blocksRoom() {
        return true;
    }

    @Override
    public boolean countsAsRevenue() {
        return true;
    }
}
