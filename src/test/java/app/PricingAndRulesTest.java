package app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.time.ZoneId;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import builder.BookingBuilder;
import exception.InvalidDateRangeException;
import exception.InvalidStateTransitionException;
import exception.RoomNotReadyException;
import model.Booking;
import model.BookingStatus;
import model.MembershipLevel;
import model.Money;

/** Extra rules from Part B that are not in Appendix A (the instructors try unseen scenarios). */
class PricingAndRulesTest {

    private ManualClock clock;
    private HotelContext hotel;

    @BeforeEach
    void setUp() {
        clock = new ManualClock(LocalDate.of(2027, 1, 5), ZoneId.systemDefault());
        hotel = new HotelContext(clock, AppConfig.readLines("rooms.txt"), "PayFast", "USD");
    }

    private Booking book(int room, LocalDate in, LocalDate out) {
        return hotel.bookingService().createBooking(new BookingBuilder()
                .guest(hotel.guestService().register("Test", "test@mail.com", null, MembershipLevel.REGULAR))
                .room(hotel.roomService().getRoom(room))
                .dates(in, out)
                .build());
    }

    @Test
    void checkOutMustBeAfterCheckIn() {
        assertThrows(InvalidDateRangeException.class,
                () -> book(101, LocalDate.of(2027, 3, 10), LocalDate.of(2027, 3, 10)));
    }

    @Test
    void decoratorsCanBeCombinedInAnyOrder() {
        Booking a = hotel.bookingService().createBooking(new BookingBuilder()
                .guest(hotel.guestService().register("A", "a@mail.com", null, MembershipLevel.REGULAR))
                .room(hotel.roomService().getRoom(101))
                .dates(LocalDate.of(2027, 3, 1), LocalDate.of(2027, 3, 3))
                .lateCheckout().extraBed().airportPickup().build());
        // (50*2 + 15*2 + 20 + 25) * 1.16 = 175 * 1.16 = 203.00
        assertEquals(Money.of("203.00"), a.getTotal());
    }

    @Test
    void checkInOnlyOnTheCheckInDate() {
        Booking b = book(101, LocalDate.of(2027, 3, 10), LocalDate.of(2027, 3, 12));
        hotel.bookingService().pay(b.getId());
        clock.setDate(LocalDate.of(2027, 3, 9));
        assertThrows(InvalidStateTransitionException.class, () -> hotel.bookingService().checkIn(b.getId()));
    }

    @Test
    void dirtyRoomCannotBeCheckedInto() {
        Booking first = book(101, LocalDate.of(2027, 3, 10), LocalDate.of(2027, 3, 12));
        Booking second = book(101, LocalDate.of(2027, 3, 12), LocalDate.of(2027, 3, 14));
        hotel.bookingService().pay(first.getId());
        hotel.bookingService().pay(second.getId());
        clock.setDate(LocalDate.of(2027, 3, 10));
        hotel.bookingService().checkIn(first.getId());
        clock.setDate(LocalDate.of(2027, 3, 12));
        hotel.bookingService().checkOut(first.getId());
        assertThrows(RoomNotReadyException.class, () -> hotel.bookingService().checkIn(second.getId()));
        hotel.housekeepingService().markRoomCleaned(101);
        hotel.bookingService().checkIn(second.getId());
        assertEquals(BookingStatus.CHECKED_IN, second.getStatus());
    }

    @Test
    void noShowOnlyOnOrAfterCheckInDate() {
        Booking b = book(101, LocalDate.of(2027, 3, 10), LocalDate.of(2027, 3, 12));
        hotel.bookingService().pay(b.getId());
        assertThrows(InvalidStateTransitionException.class, () -> hotel.bookingService().markNoShow(b.getId()));
        clock.setDate(LocalDate.of(2027, 3, 10));
        hotel.bookingService().markNoShow(b.getId());
        assertEquals(BookingStatus.NO_SHOW, b.getStatus());
    }

    @Test
    void refundGoesBackThroughTheProviderThatCharged() {
        Booking b = book(101, LocalDate.of(2027, 3, 10), LocalDate.of(2027, 3, 13));
        hotel.bookingService().pay(b.getId());                 // PayFast
        hotel.gatewaySelector().switchTo("GlobalPay");
        Money refund = hotel.bookingService().cancel(b.getId());
        assertEquals(Money.of("174.00"), refund);
        assertEquals("PayFast", b.getPayment().orElseThrow().gateway().name());
    }

    @Test
    void monthlyReport() {
        Booking b = book(101, LocalDate.of(2027, 3, 10), LocalDate.of(2027, 3, 13));   // 174.00, 3 nights
        hotel.bookingService().pay(b.getId());
        var report = hotel.reportService().monthly(java.time.YearMonth.of(2027, 3));
        assertEquals(3, report.bookedRoomNights());
        assertEquals(7 * 31, report.availableRoomNights());
        assertEquals(Money.of("174.00"), report.revenue());
    }
}
