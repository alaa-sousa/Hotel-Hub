package ui;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.Scanner;

import builder.BookingBuilder;
import command.CancelBookingCommand;
import command.CheckInCommand;
import command.CheckOutCommand;
import command.CommandHistory;
import command.CreateBookingCommand;
import exception.HotelException;
import model.Booking;
import model.Guest;
import model.MembershipLevel;
import model.Room;
import service.BookingService;
import service.GuestService;
import service.HousekeepingService;
import service.RoomService;

public class ReceptionistMenu {

    private final Scanner scanner;
    private final CommandHistory history;
    private final BookingService bookingService;
    private final HousekeepingService housekeepingService;
    private final GuestService guestService;
    private final RoomService roomService;

    public ReceptionistMenu(Scanner scanner, CommandHistory history, BookingService bookingService,
                            HousekeepingService housekeepingService, GuestService guestService,
                            RoomService roomService) {
        this.scanner = scanner;
        this.history = history;
        this.bookingService = bookingService;
        this.housekeepingService = housekeepingService;
        this.guestService = guestService;
        this.roomService = roomService;
    }

    public void show() {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("--- Receptionist ---");
            System.out.println(" 1) Create booking");
            System.out.println(" 2) List bookings");
            System.out.println(" 3) List rooms");
            System.out.println(" 4) Pay booking");
            System.out.println(" 5) Check in");
            System.out.println(" 6) Check out");
            System.out.println(" 7) Cancel booking");
            System.out.println(" 8) Mark no-show");
            System.out.println(" 9) Undo");
            System.out.println("10) Redo");
            System.out.println(" 0) Back");
            String choice = MenuInput.readLine(scanner, "Choose: ");
            try {
                switch (choice) {
                    case "1" -> createBooking();
                    case "2" -> listBookings();
                    case "3" -> listRooms();
                    case "4" -> {
                        String id = askId();
                        bookingService.pay(id);
                        System.out.println("Payment accepted. Booking " + bookingService.getBooking(id).getStatus() + ".");
                    }
                    case "5" -> {
                        history.run(new CheckInCommand(bookingService, askId()));
                        System.out.println("Checked in. Room is OCCUPIED.");
                    }
                    case "6" -> {
                        history.run(new CheckOutCommand(bookingService, housekeepingService, askId()));
                        System.out.println("Checked out. Room is DIRTY, housekeeping task created.");
                    }
                    case "7" -> cancel();
                    case "8" -> {
                        bookingService.markNoShow(askId());
                        System.out.println("Marked as NO_SHOW. No refund.");
                    }
                    case "9" -> {
                        history.undo();
                        System.out.println("Undone.");
                    }
                    case "10" -> {
                        history.redo();
                        System.out.println("Redone.");
                    }
                    case "0" -> back = true;
                    default -> System.out.println("Invalid choice.");
                }
            } catch (HotelException | IllegalArgumentException | DateTimeParseException e) {
                System.out.println("ERROR: " + e.getMessage());
            }
        }
    }

    private void createBooking() {
        System.out.println("-- Guest --");
        String name = MenuInput.readLine(scanner, "Name: ");
        String email = MenuInput.readLine(scanner, "Email: ");
        String phone = MenuInput.readLine(scanner, "Phone (empty = none): ");
        String level = MenuInput.readLine(scanner, "Membership (REGULAR/SILVER/GOLD): ");
        MembershipLevel membership = level.isBlank()
                ? MembershipLevel.REGULAR
                : MembershipLevel.valueOf(level.toUpperCase(Locale.ROOT));
        Guest guest = guestService.register(name, email, phone, membership);

        System.out.println("-- Booking --");
        Room room = roomService.getRoom(Integer.parseInt(MenuInput.readLine(scanner, "Room number: ")));
        LocalDate checkIn = LocalDate.parse(MenuInput.readLine(scanner, "Check-in (yyyy-mm-dd): "));
        LocalDate checkOut = LocalDate.parse(MenuInput.readLine(scanner, "Check-out (yyyy-mm-dd): "));

        BookingBuilder builder = new BookingBuilder().guest(guest).room(room).dates(checkIn, checkOut);
        if (yes("Extra bed (15/night)? (y/n): ")) {
            builder.extraBed();
        }
        if (yes("Airport pickup (20)? (y/n): ")) {
            builder.airportPickup();
        }
        if (yes("Late checkout (25)? (y/n): ")) {
            builder.lateCheckout();
        }
        builder.specialRequests(MenuInput.readLine(scanner, "Special requests (empty = none): "));

        CreateBookingCommand command = new CreateBookingCommand(bookingService, builder.build());
        history.run(command);
        Booking booking = command.getBooking();
        System.out.println("Booking " + booking.getId() + " created (PENDING). Total: " + booking.getTotal());
    }

    private boolean yes(String prompt) {
        return MenuInput.readLine(scanner, prompt).equalsIgnoreCase("y");
    }

    private String askId() {
        return MenuInput.readLine(scanner, "Booking id (e.g. B1): ");
    }

    private void cancel() {
        CancelBookingCommand command = new CancelBookingCommand(bookingService, askId());
        history.run(command);
        System.out.println("Cancelled. Refund paid: " + command.getRefundPaid());
    }

    private void listBookings() {
        if (bookingService.getAllBookings().isEmpty()) {
            System.out.println("(no bookings)");
        }
        for (Booking booking : bookingService.getAllBookings()) {
            System.out.println(booking);
        }
    }

    private void listRooms() {
        for (Room room : roomService.getAllRooms()) {
            System.out.println(room);
        }
    }
}
