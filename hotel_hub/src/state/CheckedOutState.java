package state;

import model.BookingStatus;

public class CheckedOutState implements BookingState {

	@Override
	public BookingStatus status() {
		return BookingStatus.CHECKED_OUT;
	}

}
