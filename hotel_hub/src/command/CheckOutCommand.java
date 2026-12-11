package command;

import model.BookingState;
import model.HousekeepingTask;
import model.RoomStatus;
import service.BookingService;
import service.HousekeepingService;

/**
 * COMMAND: check out.
 * Undo (scenario U1): booking back to CHECKED_IN, room back to OCCUPIED, housekeeping task removed.
 * Redo (scenario U2): execute() runs again, so a new task is created.
 */
public class CheckOutCommand implements Command {

    private final BookingService bookingService;
    private final HousekeepingService housekeepingService;
    private final String bookingId;

    private BookingState previousState;
    private RoomStatus previousRoomStatus;
    private HousekeepingTask createdTask;

    public CheckOutCommand(BookingService bookingService,
                           HousekeepingService housekeepingService,
                           String bookingId) {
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
        housekeepingService.removeTask(createdTask.getId());
        bookingService.restore(bookingId, previousState, previousRoomStatus);
    }

    @Override
    public String getDescription() {
        return "Check out booking #" + bookingId;
    }
}
