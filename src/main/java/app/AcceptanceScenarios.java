package app;

import java.io.OutputStream;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import builder.BookingBuilder;
import command.CancelBookingCommand;
import command.CheckInCommand;
import command.CheckOutCommand;
import command.CreateBookingCommand;
import exception.InvalidEmailException;
import exception.InvalidStateTransitionException;
import exception.PaymentDeclinedException;
import exception.RoomNotAvailableException;
import exception.UndoNotAllowedException;
import model.Booking;
import model.Guest;
import model.MembershipLevel;
import model.Money;
import model.Room;

public class AcceptanceScenarios {

    private static final int YEAR = 2027;
    private static final LocalDate BOOKING_DAY = LocalDate.of(YEAR, 1, 5);

    private final List<String> roomLines;

    public AcceptanceScenarios(List<String> roomLines) {
        this.roomLines = roomLines;
    }

    public List<ScenarioResult> runAll() {
        List<ScenarioResult> results = new ArrayList<>();
        PrintStream console = System.out;
        System.setOut(new PrintStream(OutputStream.nullOutputStream()));   // hide SDK / email prints
        try {
            results.add(run("P1", "REGULAR, Single, 3 nights, check-in 10 March, no extras", "174.00", this::p1));
            results.add(run("P2", "SILVER, Double, 2 nights, check-in 5 November, extra bed", "231.42", this::p2));
            results.add(run("P3", "GOLD, Suite, 8 nights, check-in 1 July, airport pickup + late checkout", "1702.56", this::p3));
            results.add(run("P4", "Ramadan Offer; REGULAR, Double, 3 nights, check-in 15 February", "266.22", this::p4));
            results.add(run("P5", "P2 under Standard, then manager switches to Ramadan Offer", "231.42 (unchanged)", this::p5));
            results.add(run("Y1", "Pay booking P1 with PayFast", "Payment succeeds; booking CONFIRMED", this::y1));
            results.add(run("Y2", "REGULAR, Suite, 20 nights, 1 November (3784.50); pay with GlobalPay",
                    "Declined; total 3784.50; booking PENDING", this::y2));
            results.add(run("Y3", "Manager switches to PayFast; pay the Y2 booking again", "Payment succeeds; booking CONFIRMED", this::y3));
            results.add(run("R1", "P1 paid, cancelled 1 March (9 days before)", "174.00 (100%)", () -> cancelP1On(1)));
            results.add(run("R2", "P1 paid, cancelled 6 March (4 days before)", "87.00 (50%)", () -> cancelP1On(6)));
            results.add(run("R3", "P1 paid, cancelled 9 March (1 day before)", "0.00 (0%)", () -> cancelP1On(9)));
            results.add(run("R4", "P3 (GOLD) paid, cancelled 1 day before check-in", "1702.56 (100%)", this::r4));
            results.add(run("R5", "Cancel a PENDING (unpaid) booking", "CANCELLED; refund 0.00", this::r5));
            results.add(run("L1", "Room 201 booked 10-13 March; new booking 12-14 March", "Rejected: room not available", this::l1));
            results.add(run("L2", "Room 201 booked 10-13 March; new booking 13-15 March", "Accepted", this::l2));
            results.add(run("L3", "Book room 302 (MAINTENANCE in rooms.txt)", "Rejected with a clear message", this::l3));
            results.add(run("L4", "Check in a PENDING booking", "Rejected: invalid state transition", this::l4));
            results.add(run("L5", "Full flow: book -> pay -> check in -> check out",
                    "CHECKED_OUT; room DIRTY; 1 housekeeping task; 4 emails; 4 audit events", this::l5));
            results.add(run("L6", "Housekeeping marks the room from L5 as cleaned", "Room AVAILABLE; task completed", this::l6));
            results.add(run("L7", "Guest without a phone confirms a booking", "Email sent; no SMS sent", this::l7));
            results.add(run("L8", "Create a guest with email ahmad.mail.com", "Rejected: invalid email", this::l8));
            results.add(run("U1", "After L5 (before cleaning): undo the check-out",
                    "CHECKED_IN; room OCCUPIED; 0 housekeeping tasks", this::u1));
            results.add(run("U2", "Redo after U1", "CHECKED_OUT; room DIRTY; 1 housekeeping task", this::u2));
            results.add(run("U3", "Cancel P1 on 1 March (refund 174.00 paid), then undo",
                    "Refused: refunded cancellation cannot be undone", this::u3));
        } finally {
            System.setOut(console);
        }
        return results;
    }

    public void runAndPrint() {
        List<ScenarioResult> results = runAll();
        int passed = 0;
        System.out.println();
        System.out.println("===== Acceptance scenarios (Appendix A) =====");
        for (ScenarioResult r : results) {
            System.out.println(r.id() + "  " + r.description());
            System.out.println("    expected: " + r.expected());
            System.out.println("    actual:   " + r.actual() + "   [" + (r.passed() ? "PASS" : "FAIL") + "]");
            if (!r.detail().isEmpty()) {
                System.out.println("    message:  " + r.detail());
            }
            if (r.passed()) {
                passed++;
            }
        }
        System.out.println("---------------------------------------------");
        System.out.println(passed + " / " + results.size() + " scenarios passed.");
    }

    private ScenarioResult run(String id, String description, String expected, Supplier<String[]> scenario) {
        try {
            String[] outcome = scenario.get();
            return new ScenarioResult(id, description, expected, outcome[0], outcome.length > 1 ? outcome[1] : "");
        } catch (RuntimeException e) {
            return new ScenarioResult(id, description, expected,
                    "Unexpected " + e.getClass().getSimpleName(), String.valueOf(e.getMessage()));
        }
    }

    private HotelContext newHotel() {
        return new HotelContext(new ManualClock(BOOKING_DAY, ZoneId.systemDefault()), roomLines, "PayFast", "USD");
    }

    private void setToday(HotelContext hotel, LocalDate date) {
        ((ManualClock) hotel.clock()).setDate(date);
    }

    private Guest guest(HotelContext hotel, MembershipLevel level) {
        return hotel.guestService().register("Ahmad Saleh", "ahmad@mail.com", "0599123456", level);
    }

    private Room roomOfType(HotelContext hotel, String typeName) {
        for (Room room : hotel.roomService().getAllRooms()) {
            if (room.typeName().equals(typeName) && room.isBookable()) {
                return room;
            }
        }
        throw new IllegalStateException("rooms.txt has no bookable " + typeName + " room");
    }

    private LocalDate date(int month, int day) {
        return LocalDate.of(YEAR, month, day);
    }

    private Booking create(HotelContext hotel, BookingBuilder builder) {
        return hotel.bookingService().createBooking(builder.build());
    }

    private Booking bookP1(HotelContext hotel) {
        return create(hotel, new BookingBuilder()
                .guest(guest(hotel, MembershipLevel.REGULAR))
                .room(roomOfType(hotel, "Single"))
                .dates(date(3, 10), date(3, 13)));
    }

    private Booking bookP2(HotelContext hotel) {
        return create(hotel, new BookingBuilder()
                .guest(guest(hotel, MembershipLevel.SILVER))
                .room(roomOfType(hotel, "Double"))
                .dates(date(11, 5), date(11, 7))
                .extraBed());
    }

    private Booking bookP3(HotelContext hotel) {
        return create(hotel, new BookingBuilder()
                .guest(guest(hotel, MembershipLevel.GOLD))
                .room(roomOfType(hotel, "Suite"))
                .dates(date(7, 1), date(7, 9))
                .airportPickup()
                .lateCheckout());
    }

    private Booking bookRoom201(HotelContext hotel, int fromDay, int toDay) {
        return create(hotel, new BookingBuilder()
                .guest(guest(hotel, MembershipLevel.REGULAR))
                .room(hotel.roomService().getRoom(201))
                .dates(date(3, fromDay), date(3, toDay)));
    }

    private String percent(Money part, Money whole) {
        return part.getAmount().multiply(BigDecimal.valueOf(100))
                .divide(whole.getAmount(), 0, RoundingMode.HALF_UP).toPlainString() + "%";
    }

    private String[] result(String actual) {
        return new String[] {actual};
    }

    private String[] result(String actual, String detail) {
        return new String[] {actual, detail};
    }

    private String[] p1() {
        return result(bookP1(newHotel()).getTotal().toString());
    }

    private String[] p2() {
        return result(bookP2(newHotel()).getTotal().toString());
    }

    private String[] p3() {
        return result(bookP3(newHotel()).getTotal().toString());
    }

    private String[] p4() {
        HotelContext hotel = newHotel();
        hotel.pricingService().setPolicy(hotel.pricingPolicies().get(1));
        Booking booking = create(hotel, new BookingBuilder()
                .guest(guest(hotel, MembershipLevel.REGULAR))
                .room(roomOfType(hotel, "Double"))
                .dates(date(2, 15), date(2, 18)));
        return result(booking.getTotal().toString(), "policy: " + hotel.pricingService().getPolicy().name());
    }

    private String[] p5() {
        HotelContext hotel = newHotel();
        Booking p2 = bookP2(hotel);
        Money before = p2.getTotal();
        hotel.pricingService().setPolicy(hotel.pricingPolicies().get(1));
        Booking again = hotel.bookingService().getBooking(p2.getId());
        String unchanged = again.getTotal().equals(before) ? " (unchanged)" : " (changed!)";
        return result(again.getTotal() + unchanged, "active policy now: " + hotel.pricingService().getPolicy().name());
    }

    private String[] y1() {
        HotelContext hotel = newHotel();
        hotel.gatewaySelector().switchTo("PayFast");
        Booking p1 = bookP1(hotel);
        hotel.bookingService().pay(p1.getId());
        return result("Payment succeeds; booking " + p1.getStatus(),
                "paid through " + p1.getPayment().orElseThrow().gateway().name());
    }

    private Booking bookY2(HotelContext hotel) {
        return create(hotel, new BookingBuilder()
                .guest(guest(hotel, MembershipLevel.REGULAR))
                .room(roomOfType(hotel, "Suite"))
                .dates(date(11, 1), date(11, 21)));
    }

    private String[] y2() {
        HotelContext hotel = newHotel();
        hotel.gatewaySelector().switchTo("GlobalPay");
        Booking y2 = bookY2(hotel);
        try {
            hotel.bookingService().pay(y2.getId());
            return result("Paid (should have been declined); booking " + y2.getStatus());
        } catch (PaymentDeclinedException e) {
            return result("Declined; total " + y2.getTotal() + "; booking " + y2.getStatus(), e.getMessage());
        }
    }

    private String[] y3() {
        HotelContext hotel = newHotel();
        hotel.gatewaySelector().switchTo("GlobalPay");
        Booking y2 = bookY2(hotel);
        try {
            hotel.bookingService().pay(y2.getId());
        } catch (PaymentDeclinedException expected) {
            // first try with GlobalPay is declined (Y2)
        }
        hotel.gatewaySelector().switchTo("PayFast");
        hotel.bookingService().pay(y2.getId());
        return result("Payment succeeds; booking " + y2.getStatus(),
                "paid through " + y2.getPayment().orElseThrow().gateway().name());
    }

    private String[] cancelP1On(int marchDay) {
        HotelContext hotel = newHotel();
        Booking p1 = bookP1(hotel);
        hotel.bookingService().pay(p1.getId());
        setToday(hotel, date(3, marchDay));
        Money refund = hotel.bookingService().cancel(p1.getId());
        return result(refund + " (" + percent(refund, p1.getTotal()) + ")", "booking is " + p1.getStatus());
    }

    private String[] r4() {
        HotelContext hotel = newHotel();
        Booking p3 = bookP3(hotel);
        hotel.bookingService().pay(p3.getId());
        setToday(hotel, date(6, 30));
        Money refund = hotel.bookingService().cancel(p3.getId());
        return result(refund + " (" + percent(refund, p3.getTotal()) + ")", "GOLD member, booking is " + p3.getStatus());
    }

    private String[] r5() {
        HotelContext hotel = newHotel();
        Booking booking = bookP1(hotel);
        Money refund = hotel.bookingService().cancel(booking.getId());
        return result(booking.getStatus() + "; refund " + refund);
    }

    private String[] l1() {
        HotelContext hotel = newHotel();
        bookRoom201(hotel, 10, 13);
        try {
            bookRoom201(hotel, 12, 14);
            return result("Accepted (should have been rejected)");
        } catch (RoomNotAvailableException e) {
            return result("Rejected: room not available", e.getMessage());
        }
    }

    private String[] l2() {
        HotelContext hotel = newHotel();
        bookRoom201(hotel, 10, 13);
        Booking second = bookRoom201(hotel, 13, 15);
        return result("Accepted", "new booking " + second.getId() + " is " + second.getStatus());
    }

    private String[] l3() {
        HotelContext hotel = newHotel();
        try {
            create(hotel, new BookingBuilder()
                    .guest(guest(hotel, MembershipLevel.REGULAR))
                    .room(hotel.roomService().getRoom(302))
                    .dates(date(3, 10), date(3, 12)));
            return result("Accepted (should have been rejected)");
        } catch (RoomNotAvailableException e) {
            return result("Rejected with a clear message", e.getMessage());
        }
    }

    private String[] l4() {
        HotelContext hotel = newHotel();
        Booking booking = bookP1(hotel);
        setToday(hotel, date(3, 10));
        try {
            hotel.bookingService().checkIn(booking.getId());
            return result("Checked in (should have been rejected)");
        } catch (InvalidStateTransitionException e) {
            return result("Rejected: invalid state transition", e.getMessage());
        }
    }

    private Booking fullFlow(HotelContext hotel) {
        CreateBookingCommand create = new CreateBookingCommand(hotel.bookingService(), new BookingBuilder()
                .guest(guest(hotel, MembershipLevel.REGULAR))
                .room(hotel.roomService().getRoom(201))
                .dates(date(3, 10), date(3, 13))
                .build());
        hotel.commandHistory().run(create);
        Booking booking = create.getBooking();
        hotel.bookingService().pay(booking.getId());
        setToday(hotel, date(3, 10));
        hotel.commandHistory().run(new CheckInCommand(hotel.bookingService(), booking.getId()));
        setToday(hotel, date(3, 13));
        hotel.commandHistory().run(new CheckOutCommand(hotel.bookingService(), hotel.housekeepingService(), booking.getId()));
        return booking;
    }

    private int auditEvents(HotelContext hotel) {
        int count = 0;
        for (String entry : hotel.auditLog().getEntries()) {
            if (entry.contains(" -> ")) {   // lines written by AuditLogNotifier
                count++;
            }
        }
        return count;
    }

    private String[] l5() {
        HotelContext hotel = newHotel();
        Booking booking = fullFlow(hotel);
        String actual = booking.getStatus() + "; room " + booking.getRoom().getStatus()
                + "; " + hotel.housekeepingService().getOpenTasks().size() + " housekeeping task"
                + "; " + hotel.emailNotifier().getSentEmails().size() + " emails"
                + "; " + auditEvents(hotel) + " audit events";
        return result(actual, hotel.smsNotifier().getSentSms().size() + " SMS too (guest has a phone), "
                + hotel.auditLog().size() + " audit lines in total incl. commands");
    }

    private String[] l6() {
        HotelContext hotel = newHotel();
        Booking booking = fullFlow(hotel);
        hotel.housekeepingService().markRoomCleaned(booking.getRoom().getNumber());
        boolean taskDone = hotel.housekeepingService().getOpenTasks().isEmpty();
        return result("Room " + booking.getRoom().getStatus() + "; task " + (taskDone ? "completed" : "still open"));
    }

    private String[] l7() {
        HotelContext hotel = newHotel();
        Guest noPhone = hotel.guestService().register("Sara Odeh", "sara@mail.com", "", MembershipLevel.REGULAR);
        Booking booking = create(hotel, new BookingBuilder()
                .guest(noPhone).room(roomOfType(hotel, "Single")).dates(date(3, 10), date(3, 12)));
        int emailsBefore = hotel.emailNotifier().getSentEmails().size();
        hotel.bookingService().pay(booking.getId());
        boolean emailSent = hotel.emailNotifier().getSentEmails().size() > emailsBefore;
        boolean noSms = hotel.smsNotifier().getSentSms().isEmpty();
        return result((emailSent ? "Email sent" : "No email") + "; " + (noSms ? "no SMS sent" : "SMS sent"),
                "booking " + booking.getStatus());
    }

    private String[] l8() {
        HotelContext hotel = newHotel();
        try {
            hotel.guestService().register("Ahmad", "ahmad.mail.com", null, MembershipLevel.REGULAR);
            return result("Accepted (should have been rejected)");
        } catch (InvalidEmailException e) {
            return result("Rejected: invalid email", e.getMessage());
        }
    }

    private String[] u1() {
        HotelContext hotel = newHotel();
        Booking booking = fullFlow(hotel);
        hotel.commandHistory().undo();
        return result(booking.getStatus() + "; room " + booking.getRoom().getStatus() + "; "
                + hotel.housekeepingService().getOpenTasks().size() + " housekeeping tasks");
    }

    private String[] u2() {
        HotelContext hotel = newHotel();
        Booking booking = fullFlow(hotel);
        hotel.commandHistory().undo();
        hotel.commandHistory().redo();
        return result(booking.getStatus() + "; room " + booking.getRoom().getStatus() + "; "
                + hotel.housekeepingService().getOpenTasks().size() + " housekeeping task");
    }

    private String[] u3() {
        HotelContext hotel = newHotel();
        Booking p1 = bookP1(hotel);
        hotel.bookingService().pay(p1.getId());
        setToday(hotel, date(3, 1));
        CancelBookingCommand cancel = new CancelBookingCommand(hotel.bookingService(), p1.getId());
        hotel.commandHistory().run(cancel);
        try {
            hotel.commandHistory().undo();
            return result("Undone (should have been refused); booking " + p1.getStatus());
        } catch (UndoNotAllowedException e) {
            return result("Refused: refunded cancellation cannot be undone",
                    e.getMessage() + " Booking stays " + p1.getStatus() + ", refund " + cancel.getRefundPaid() + ".");
        }
    }
}
