package model;

import state.BookingState;
import state.PendingState;
import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;

public class Booking {
	private int id;
	private final Guest guest;
	private final Room room;
	private final DateRange dates;
	private final boolean extraBed;
	private final boolean airportPickup;
    private final boolean lateCheckout;
    private final String specialRequests;
    private Money total;
    private Money paidAmount;
    private String transactionId;
    private Money refundAmount;
    private boolean refunded;
    private BookingState state;
    
    public Booking(Guest guest, Room room, DateRange dates, boolean extraBed, boolean airportPickup, boolean lateCheckout, String specialRequests, BookingState initialState) {
    	this.guest = Objects.requireNonNull(guest, "guest");
        this.room = Objects.requireNonNull(room, "room");
        this.dates = Objects.requireNonNull(dates, "dates");
        this.extraBed = extraBed;
        this.airportPickup = airportPickup;
        this.lateCheckout = lateCheckout;
        this.specialRequests = specialRequests;
        this.state = Objects.requireNonNull(initialState, "initialState");
    }
    
    public void pay(Money amount, String txId) {
        BookingState next = state.pay(this);
        this.paidAmount = amount;
        this.transactionId = txId;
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

    public void cancel() {
    	this.state = state.cancel(this); 
    }

    public void markNoShow(LocalDate today) {
    	this.state = state.markNoShow(this, today); 
    }
    
    public void restoreState(BookingState previous) {
        this.state = Objects.requireNonNull(previous, "previous");
    }
    
    public void assignId(int id) {
        if (this.id != 0) throw new IllegalStateException("Booking id already assigned");
        this.id = id;
    }

    public void applyPrice(Money total) {
        if (this.total != null) throw new IllegalStateException("Price already applied");
        this.total = Objects.requireNonNull(total, "total");
    }

    public void recordRefund(Money amount) {
        this.refundAmount = Objects.requireNonNull(amount, "amount");
        this.refunded = true;
    }
    
    public int getId() { return id; }
    public Guest getGuest() { return guest; }
    public Room getRoom() { return room; }
    public DateRange getDates() { return dates; }
    public boolean hasExtraBed() { return extraBed; }
    public boolean hasAirportPickup() { return airportPickup; }
    public boolean hasLateCheckout() { return lateCheckout; }
    public Optional<String> getSpecialRequests() { return Optional.ofNullable(specialRequests); }
    public Money getTotal() { return total; }
    public Money getPaidAmount() { return paidAmount; }
    public String getTransactionId() { return transactionId; }
    public Money getRefundAmount() { return refundAmount; }
    public boolean isRefunded() { return refunded; }
    public BookingState getState() { return state; }
    public BookingStatus getStatus() { return state.status(); }
    
    
}
