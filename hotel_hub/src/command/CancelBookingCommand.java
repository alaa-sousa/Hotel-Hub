package command;

import java.math.BigDecimal;

import exception.UndoNotAllowedException;
import model.BookingState;
import model.RoomStatus;
import service.BookingService;

/**
 * COMMAND: cancel a booking.
 * Undo is refused if a refund was already paid back (scenario U3),
 * because the money has left the hotel and cannot be taken back automatically.
 */
public class CancelBookingCommand implements Command {

    private final BookingService service;
    private final String bookingId;

    private BookingState previousState;
    private RoomStatus previousRoomStatus;
    private BigDecimal refundPaid = BigDecimal.ZERO;

    public CancelBookingCommand(BookingService service, String bookingId) {
        this.service = service;
        this.bookingId = bookingId;
    }

    @Override
    public void execute() {
        previousState = service.getBooking(bookingId).getState();
        previousRoomStatus = service.getBooking(bookingId).getRoom().getStatus();
        refundPaid = service.cancel(bookingId);
    }

    @Override
    public void undo() {
        if (refundPaid.signum() > 0) {
            throw new UndoNotAllowedException("A refund of " + refundPaid
                    + " was already paid to the guest, so this cancellation cannot be undone.");
        }
        service.restore(bookingId, previousState, previousRoomStatus);
    }

    public BigDecimal getRefundPaid() {
        return refundPaid;
    }

    @Override
    public String getDescription() {
        return "Cancel booking #" + bookingId;
    }
}
