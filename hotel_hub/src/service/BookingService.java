package service;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import exception.BookingNotFoundException;
import exception.PaymentDeclinedException;
import exception.RoomNotAvailableException;
import exception.RoomNotReadyException;
import model.Booking;
import model.BookingState;
import model.BookingStatus;
import model.Guest;
import model.HousekeepingTask;
import model.Room;
import model.RoomStatus;
import notification.BookingEvent;
import notification.EventPublisher;
import payment.PaymentProcessor;
import payment.PaymentResult;
import refund.RefundService;
import repository.Repository;

/**
 * The receptionist's use cases: create, pay, check in, check out, cancel, no-show.
 * Every dependency comes through the constructor (Main creates them).
 * The booking's State object decides if an action is allowed; this class never
 * checks the booking status with if/switch.
 */
public class BookingService {

    private final Repository<Booking, String> bookingRepository;
    private final PaymentProcessor paymentProcessor;
    private final RefundService refundService;
    private final HousekeepingService housekeepingService;
    private final EventPublisher publisher;
    private final Clock clock;

    // bookingId -> transaction id of its payment (only paid bookings are here)
    private final Map<String, String> payments = new HashMap<>();

    public BookingService(Repository<Booking, String> bookingRepository,
                          PaymentProcessor paymentProcessor,
                          RefundService refundService,
                          HousekeepingService housekeepingService,
                          EventPublisher publisher,
                          Clock clock) {
        this.bookingRepository = bookingRepository;
        this.paymentProcessor = paymentProcessor;
        this.refundService = refundService;
        this.housekeepingService = housekeepingService;
        this.publisher = publisher;
        this.clock = clock;
    }

    // ------------------------------------------------------------------ queries

    public Booking getBooking(String bookingId) {
        return bookingRepository.findById(bookingId)
                .orElseThrow(() -> new BookingNotFoundException(bookingId));
    }

    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    public boolean isPaid(String bookingId) {
        return payments.containsKey(bookingId);
    }

    private LocalDate today() {
        return LocalDate.now(clock);
    }

    // ------------------------------------------------------------------ actions

    /** The booking is already built (and priced) by BookingBuilder. Scenarios L1, L2, L3. */
    public void createBooking(Booking booking) {
        Room room = booking.getRoom();
        if (room.getStatus() == RoomStatus.MAINTENANCE) {
            throw new RoomNotAvailableException("Room " + room.getNumber() + " is under maintenance.");
        }
        for (Booking other : bookingRepository.findAll()) {
            boolean sameRoom = other.getRoom().getNumber() == room.getNumber();
            if (sameRoom && other.isActive() && other.getDates().overlaps(booking.getDates())) {
                throw new RoomNotAvailableException("Room " + room.getNumber()
                        + " is already booked for these dates.");
            }
        }
        bookingRepository.save(booking);
        publish(booking, null);
    }

    /** Scenarios Y1, Y2, Y3. A declined payment leaves the booking PENDING. */
    public void pay(String bookingId) {
        Booking booking = getBooking(bookingId);
        BookingStatus before = booking.getStatus();
        PaymentResult result = paymentProcessor.pay(bookingId, booking.getTotal().getAmount());
        if (!result.success()) {
            throw new PaymentDeclinedException(result.message());
        }
        booking.confirm();                       // State: PENDING -> CONFIRMED
        payments.put(bookingId, result.transactionId());
        publish(booking, before);
    }

    /** Scenario L4: the State throws if the booking is not CONFIRMED. */
    public void checkIn(String bookingId) {
        Booking booking = getBooking(bookingId);
        Room room = booking.getRoom();
        if (room.getStatus() == RoomStatus.DIRTY || room.getStatus() == RoomStatus.MAINTENANCE) {
            throw new RoomNotReadyException(room.getNumber(), room.getStatus().name());
        }
        BookingStatus before = booking.getStatus();
        booking.checkIn(today());                // State checks: CONFIRMED and today == check-in date
        room.setStatus(RoomStatus.OCCUPIED);
        publish(booking, before);
    }

    /** Scenario L5. Returns the housekeeping task so the command can undo it. */
    public HousekeepingTask checkOut(String bookingId) {
        Booking booking = getBooking(bookingId);
        BookingStatus before = booking.getStatus();
        booking.checkOut();                      // State: CHECKED_IN -> CHECKED_OUT
        booking.getRoom().setStatus(RoomStatus.DIRTY);
        HousekeepingTask task = housekeepingService.createTask(booking.getRoom());
        publish(booking, before);
        return task;
    }

    /**
     * Scenarios R1-R5. Returns the refund that was paid back (0.00 if none).
     * Only a paid booking gets a refund; an unpaid (PENDING) one just gets cancelled.
     */
    public BigDecimal cancel(String bookingId) {
        Booking booking = getBooking(bookingId);
        BookingStatus before = booking.getStatus();
        booking.cancel();                        // State decides if cancel is allowed

        BigDecimal refund = BigDecimal.ZERO.setScale(2);
        if (isPaid(bookingId)) {
            refund = refundService.calculateRefund(booking.getTotal().getAmount(),
                    today(), booking.getDates().getCheckIn());
            if (refund.signum() > 0) {
                paymentProcessor.refund(payments.get(bookingId), refund);
            }
        }
        publish(booking, before);
        return refund;
    }

    public void markNoShow(String bookingId) {
        Booking booking = getBooking(bookingId);
        BookingStatus before = booking.getStatus();
        booking.markNoShow(today());             // State checks: CONFIRMED and on/after check-in date
        publish(booking, before);
    }

    // ------------------------------------------------------------------ used by undo

    /** Undo of CreateBookingCommand. */
    public void removeBooking(String bookingId) {
        bookingRepository.deleteById(bookingId);
    }

    /** Undo of check-in / check-out / cancel: put the booking and room back as they were. */
    public void restore(String bookingId, BookingState previousState, RoomStatus previousRoomStatus) {
        Booking booking = getBooking(bookingId);
        BookingStatus before = booking.getStatus();
        booking.restoreState(previousState);
        booking.getRoom().setStatus(previousRoomStatus);
        publish(booking, before);
    }

    // ------------------------------------------------------------------ helpers

    private void publish(Booking booking, BookingStatus oldStatus) {
        Guest guest = booking.getGuest();
        String phone = guest.getPhone().map(String::valueOf).orElse(null);
        publisher.publish(new BookingEvent(
                booking.getId(),
                guest.getName(),
                String.valueOf(guest.getEmail()),
                phone,
                booking.getRoom().getNumber(),
                oldStatus,
                booking.getStatus()));
    }
}
