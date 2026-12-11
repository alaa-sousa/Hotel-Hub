package state;

import model.BookingStatus;

public class CancelledState implements BookingState {

    @Override
    public BookingStatus status() {
        return BookingStatus.CANCELLED;
    }
}
