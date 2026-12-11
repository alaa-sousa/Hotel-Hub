package state;

import model.Booking;
import model.BookingStatus;

public class PendingState implements BookingState {

    @Override
    public BookingStatus status() {
        return BookingStatus.PENDING;
    }

    @Override
    public BookingState pay(Booking booking) {
        return new ConfirmedState();
    }

    @Override
    public BookingState cancel(Booking booking) {
        return new CancelledState();
    }

    @Override
    public boolean blocksRoom() {
        return true;
    }
}
