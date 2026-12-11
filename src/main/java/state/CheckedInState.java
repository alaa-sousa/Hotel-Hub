package state;

import model.Booking;
import model.BookingStatus;

public class CheckedInState implements BookingState {

    @Override
    public BookingStatus status() {
        return BookingStatus.CHECKED_IN;
    }

    @Override
    public BookingState checkOut(Booking booking) {
        return new CheckedOutState();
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
