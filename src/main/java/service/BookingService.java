package service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

import exception.BookingNotFoundException;
import exception.RoomNotAvailableException;
import model.Booking;
import model.BookingStatus;
import model.Guest;
import model.HousekeepingTask;
import model.Money;
import model.Room;
import model.RoomStatus;
import notification.BookingEvent;
import notification.EventPublisher;
import payment.PaymentGateway;
import payment.PaymentGatewaySelector;
import payment.PaymentRecord;
import pricing.PricingService;
import refund.RefundService;
import repository.Repository;
import state.BookingState;

public class BookingService {

    private final Repository<Booking, String> bookingRepository;
    private final PricingService pricingService;
    private final PaymentGatewaySelector gatewaySelector;
    private final RefundService refundService;
    private final HousekeepingService housekeepingService;
    private final EventPublisher publisher;
    private final Clock clock;
    private int nextId = 1;

    public BookingService(Repository<Booking, String> bookingRepository,
                          PricingService pricingService,
                          PaymentGatewaySelector gatewaySelector,
                          RefundService refundService,
                          HousekeepingService housekeepingService,
                          EventPublisher publisher,
                          Clock clock) {
        this.bookingRepository = bookingRepository;
        this.pricingService = pricingService;
        this.gatewaySelector = gatewaySelector;
        this.refundService = refundService;
        this.housekeepingService = housekeepingService;
        this.publisher = publisher;
        this.clock = clock;
    }

    public Booking getBooking(String bookingId) {
        return bookingRepository.findById(bookingId.trim().toUpperCase())
                .orElseThrow(() -> new BookingNotFoundException(bookingId));
    }

    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    private LocalDate today() {
        return LocalDate.now(clock);
    }

    public Booking createBooking(Booking booking) {
        Room room = booking.getRoom();
        if (!room.isBookable()) {
            throw new RoomNotAvailableException("Room " + room.getNumber() + " is under "
                    + room.getStatus() + " and cannot be booked.");
        }
        for (Booking other : bookingRepository.findAll()) {
            boolean sameRoom = other.getRoom().getNumber() == room.getNumber();
            if (other != booking && sameRoom && other.blocksRoom() && other.getDates().overlaps(booking.getDates())) {
                throw new RoomNotAvailableException("Room " + room.getNumber() + " is not available for "
                        + booking.getDates() + " (already booked " + other.getDates() + ").");
            }
        }
        if (!booking.hasPrice()) {
            booking.applyPrice(pricingService.priceFor(booking));
        }
        if (!booking.hasId()) {
            booking.assignId("B" + nextId);
            nextId++;
        }
        bookingRepository.save(booking);
        publish(booking, null);
        return booking;
    }

    public void pay(String bookingId) {
        Booking booking = getBooking(bookingId);
        BookingStatus before = booking.getStatus();
        booking.pay(() -> {
            PaymentGateway gateway = gatewaySelector.active();
            String transactionId = gateway.charge(booking.getId(), booking.getTotal());
            return new PaymentRecord(gateway, transactionId, booking.getTotal());
        });
        publish(booking, before);
    }

    public void checkIn(String bookingId) {
        Booking booking = getBooking(bookingId);
        BookingStatus before = booking.getStatus();
        booking.checkIn(today());
        publish(booking, before);
    }

    public HousekeepingTask checkOut(String bookingId) {
        Booking booking = getBooking(bookingId);
        BookingStatus before = booking.getStatus();
        booking.checkOut();
        HousekeepingTask task = housekeepingService.createTask(booking.getRoom(), booking.getId());
        publish(booking, before);
        return task;
    }

    public Money cancel(String bookingId) {
        Booking booking = getBooking(bookingId);
        BookingStatus before = booking.getStatus();
        booking.cancel(() -> refundFor(booking));
        publish(booking, before);
        return booking.getRefund();
    }

    private Money refundFor(Booking booking) {
        return booking.getPayment().map(payment -> {
            Money amount = refundService.calculateRefund(booking, payment.amount());
            if (amount.isPositive()) {
                payment.gateway().refund(payment.transactionId(), amount);
            }
            return amount;
        }).orElse(Money.ZERO);
    }

    public void markNoShow(String bookingId) {
        Booking booking = getBooking(bookingId);
        BookingStatus before = booking.getStatus();
        booking.markNoShow(today());
        publish(booking, before);
    }

    public void removeBooking(String bookingId) {
        bookingRepository.deleteById(bookingId);
    }

    public void restore(String bookingId, BookingState previousState, RoomStatus previousRoomStatus) {
        Booking booking = getBooking(bookingId);
        BookingStatus before = booking.getStatus();
        booking.restore(previousState, previousRoomStatus);
        publish(booking, before);
    }

    private void publish(Booking booking, BookingStatus oldStatus) {
        Guest guest = booking.getGuest();
        publisher.publish(new BookingEvent(
                booking.getId(),
                guest.getName(),
                guest.getEmail().getValue(),
                guest.getPhone().orElse(null),
                booking.getRoom().getNumber(),
                oldStatus,
                booking.getStatus()));
    }
}
