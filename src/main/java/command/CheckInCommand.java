package command;

import model.RoomStatus;
import service.BookingService;
import state.BookingState;

public class CheckInCommand implements Command {

    private final BookingService service;
    private final String bookingId;

    private BookingState previousState;
    private RoomStatus previousRoomStatus;

    public CheckInCommand(BookingService service, String bookingId) {
        this.service = service;
        this.bookingId = bookingId;
    }

    @Override
    public void execute() {
        previousState = service.getBooking(bookingId).getState();
        previousRoomStatus = service.getBooking(bookingId).getRoom().getStatus();
        service.checkIn(bookingId);
    }

    @Override
    public void undo() {
        service.restore(bookingId, previousState, previousRoomStatus);
    }

    @Override
    public String getDescription() {
        return "Check in booking " + bookingId;
    }
}
