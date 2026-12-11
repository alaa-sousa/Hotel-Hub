package command;

import exception.RefundAlreadyPaidException;
import model.Money;
import model.RoomStatus;
import service.BookingService;
import state.BookingState;

public class CancelBookingCommand implements Command {

    private final BookingService service;
    private final String bookingId;

    private BookingState previousState;
    private RoomStatus previousRoomStatus;
    private Money refundPaid = Money.ZERO;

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
        if (refundPaid.isPositive()) {
            throw new RefundAlreadyPaidException("Cannot undo: a refund of " + refundPaid
                    + " was already paid back to the guest for booking " + bookingId
                    + ". A refunded cancellation cannot be undone.");
        }
        service.restore(bookingId, previousState, previousRoomStatus);
    }

    public Money getRefundPaid() {
        return refundPaid;
    }

    @Override
    public String getDescription() {
        return "Cancel booking " + bookingId;
    }
}
