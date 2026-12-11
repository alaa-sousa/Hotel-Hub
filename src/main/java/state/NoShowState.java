package state;

import model.BookingStatus;

public class NoShowState implements BookingState {

    @Override
    public BookingStatus status() {
        return BookingStatus.NO_SHOW;
    }
}
