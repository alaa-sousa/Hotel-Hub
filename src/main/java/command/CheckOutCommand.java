package command;

import exception.UndoNotAllowedException;
import model.HousekeepingTask;
import model.RoomStatus;
import service.BookingService;
import service.HousekeepingService;
import state.BookingState;

public class CheckOutCommand implements Command {

    private final BookingService bookingService;
    private final HousekeepingService housekeepingService;
    private final String bookingId;

    private BookingState previousState;
    private RoomStatus previousRoomStatus;
    private HousekeepingTask createdTask;

    public CheckOutCommand(BookingService bookingService, HousekeepingService housekeepingService, String bookingId) {
        this.bookingService = bookingService;
        this.housekeepingService = housekeepingService;
        this.bookingId = bookingId;
    }

    @Override
    public void execute() {
        previousState = bookingService.getBooking(bookingId).getState();
        previousRoomStatus = bookingService.getBooking(bookingId).getRoom().getStatus();
        createdTask = bookingService.checkOut(bookingId);
    }

    @Override
    public void undo() {
        if (housekeepingService.isCompleted(createdTask.getId())) {
            throw new UndoNotAllowedException("Room " + createdTask.getRoom().getNumber()
                    + " was already cleaned, so the check-out cannot be undone.");
        }
        housekeepingService.removeTask(createdTask.getId());
        bookingService.restore(bookingId, previousState, previousRoomStatus);
    }

    @Override
    public String getDescription() {
        return "Check out booking " + bookingId;
    }
}
