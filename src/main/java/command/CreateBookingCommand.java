package command;

import exception.UndoNotAllowedException;
import model.Booking;
import service.BookingService;

public class CreateBookingCommand implements Command {

    private final BookingService service;
    private final Booking booking;

    public CreateBookingCommand(BookingService service, Booking booking) {
        this.service = service;
        this.booking = booking;
    }

    @Override
    public void execute() {
        service.createBooking(booking);
    }

    @Override
    public void undo() {
        if (booking.isPaid()) {
            throw new UndoNotAllowedException("Booking " + booking.getId()
                    + " is already paid. Cancel it instead, so the refund rules apply.");
        }
        service.removeBooking(booking.getId());
    }

    public Booking getBooking() {
        return booking;
    }

    @Override
    public String getDescription() {
        return "Create booking " + booking.getId() + " (room " + booking.getRoom().getNumber() + ")";
    }
}
