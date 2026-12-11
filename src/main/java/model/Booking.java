package model;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;

import payment.PaymentRecord;
import state.BookingState;

public class Booking {

    private String id;
    private final Guest guest;
    private final Room room;
    private final DateRange dates;
    private final boolean extraBed;
    private final boolean airportPickup;
    private final boolean lateCheckout;
    private final String specialRequests;

    private Money total;
    private PaymentRecord payment; 
    private Money refund = Money.ZERO; 
    private BookingState state;

    public Booking(Guest guest, Room room, DateRange dates, boolean extraBed, boolean airportPickup,
                   boolean lateCheckout, String specialRequests, BookingState initialState) {
        this.guest = Objects.requireNonNull(guest, "guest");
        this.room = Objects.requireNonNull(room, "room");
        this.dates = Objects.requireNonNull(dates, "dates");
        this.extraBed = extraBed;
        this.airportPickup = airportPickup;
        this.lateCheckout = lateCheckout;
        this.specialRequests = specialRequests;
        this.state = Objects.requireNonNull(initialState, "initialState");
    }

    public void pay(Supplier<PaymentRecord> charge) {
        BookingState next = state.pay(this);
        this.payment = charge.get();
        this.state = next;
    }

    public void checkIn(LocalDate today) {
        BookingState next = state.checkIn(this, today);
        room.markOccupied();
        this.state = next;
    }

    public void checkOut() {
        BookingState next = state.checkOut(this);
        room.markDirty();
        this.state = next;
    }

    public void cancel(Supplier<Money> refundAction) {
        BookingState next = state.cancel(this);
        this.refund = refundAction.get();
        this.state = next;
    }

    public void markNoShow(LocalDate today) {
        this.state = state.markNoShow(this, today);
    }

    public void restore(BookingState previousState, RoomStatus previousRoomStatus) {
        this.state = Objects.requireNonNull(previousState, "previousState");
        room.restoreStatus(previousRoomStatus);
    }

    public void assignId(String id) {
        if (this.id != null) {
            throw new IllegalStateException("Booking id already assigned.");
        }
        this.id = Objects.requireNonNull(id, "id");
    }

    public void applyPrice(Money total) {
        if (this.total != null) {
            throw new IllegalStateException("Price already applied.");
        }
        this.total = Objects.requireNonNull(total, "total");
    }

    public boolean blocksRoom() {
        return state.blocksRoom();
    }

    public boolean countsAsRevenue() {
        return state.countsAsRevenue();
    }

    public boolean isPaid() {
        return payment != null;
    }

    public boolean hasId() {
        return id != null;
    }

    public boolean hasPrice() {
        return total != null;
    }

    public String getId() { return id; }
    public Guest getGuest() { return guest; }
    public Room getRoom() { return room; }
    public DateRange getDates() { return dates; }
    public int getNights() { return dates.nights(); }
    public boolean hasExtraBed() { return extraBed; }
    public boolean hasAirportPickup() { return airportPickup; }
    public boolean hasLateCheckout() { return lateCheckout; }
    public Optional<String> getSpecialRequests() { return Optional.ofNullable(specialRequests); }
    public Money getTotal() { return total; }
    public Optional<PaymentRecord> getPayment() { return Optional.ofNullable(payment); }
    public Money getRefund() { return refund; }
    public BookingState getState() { return state; }
    public BookingStatus getStatus() { return state.status(); }

    @Override
    public String toString() {
        return id + " | " + guest.getName() + " | room " + room.getNumber() + " (" + room.typeName() + ") | "
                + dates + " | " + getStatus() + " | total " + total;
    }
}
