package ui;

import java.math.BigDecimal;
import java.util.Scanner;

import command.CancelBookingCommand;
import command.CheckInCommand;
import command.CheckOutCommand;
import command.CommandHistory;
import model.Booking;
import service.BookingService;
import service.HousekeepingService;

/**
 * Receptionist menu. Check-in, check-out and cancel go through Command objects
 * so they can be undone and redone.
 * TODO (needs person A's BookingBuilder): create booking -> CreateBookingCommand.
 */
public class ReceptionistMenu {

    private final Scanner scanner;
    private final CommandHistory history;
    private final BookingService bookingService;
    private final HousekeepingService housekeepingService;

    public ReceptionistMenu(Scanner scanner, CommandHistory history,
                            BookingService bookingService, HousekeepingService housekeepingService) {
        this.scanner = scanner;
        this.history = history;
        this.bookingService = bookingService;
        this.housekeepingService = housekeepingService;
    }

    public void show() {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("--- Receptionist ---");
            System.out.println("1) Create booking   (TODO)");
            System.out.println("2) List bookings");
            System.out.println("3) Pay booking");
            System.out.println("4) Check in");
            System.out.println("5) Check out");
            System.out.println("6) Cancel booking");
            System.out.println("7) Mark no-show");
            System.out.println("8) Undo");
            System.out.println("9) Redo");
            System.out.println("0) Back");
            String choice = MenuInput.readLine(scanner, "Choose: ");
            try {
                switch (choice) {
                    case "1" -> System.out.println("Not available yet.");
                    case "2" -> listBookings();
                    case "3" -> {
                        bookingService.pay(askId());
                        System.out.println("Payment accepted. Booking CONFIRMED.");
                    }
                    case "4" -> {
                        history.run(new CheckInCommand(bookingService, askId()));
                        System.out.println("Checked in.");
                    }
                    case "5" -> {
                        history.run(new CheckOutCommand(bookingService, housekeepingService, askId()));
                        System.out.println("Checked out. Room is DIRTY, housekeeping task created.");
                    }
                    case "6" -> cancel();
                    case "7" -> {
                        bookingService.markNoShow(askId());
                        System.out.println("Marked as NO_SHOW. No refund.");
                    }
                    case "8" -> { history.undo(); System.out.println("Undone."); }
                    case "9" -> { history.redo(); System.out.println("Redone."); }
                    case "0" -> back = true;
                    default -> System.out.println("Invalid choice.");
                }
            } catch (RuntimeException e) {
                // every custom exception carries a clear message for the user
                System.out.println("ERROR: " + e.getMessage());
            }
        }
    }

    private String askId() {
        return MenuInput.readLine(scanner, "Booking id: ");
    }

    private void cancel() {
        CancelBookingCommand command = new CancelBookingCommand(bookingService, askId());
        history.run(command);
        BigDecimal refund = command.getRefundPaid();
        System.out.println("Cancelled. Refund: " + refund);
    }

    private void listBookings() {
        if (bookingService.getAllBookings().isEmpty()) {
            System.out.println("(no bookings)");
        }
        for (Booking b : bookingService.getAllBookings()) {
            System.out.println("#" + b.getId() + "  room " + b.getRoom().getNumber()
                    + "  " + b.getStatus() + "  total " + b.getTotal().getAmount());
        }
    }
}
