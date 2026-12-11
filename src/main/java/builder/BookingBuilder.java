package builder;

import java.time.LocalDate;

import exception.InvalidBookingException;
import model.Booking;
import model.DateRange;
import model.Guest;
import model.Room;
import state.PendingState;

public class BookingBuilder {

    private Guest guest;
    private Room room;
    private LocalDate checkIn;
    private LocalDate checkOut;
    private boolean extraBed;
    private boolean airportPickup;
    private boolean lateCheckout;
    private String specialRequests;

    public BookingBuilder guest(Guest guest) {
        this.guest = guest;
        return this;
    }

    public BookingBuilder room(Room room) {
        this.room = room;
        return this;
    }

    public BookingBuilder dates(LocalDate checkIn, LocalDate checkOut) {
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        return this;
    }

    public BookingBuilder extraBed() {
        this.extraBed = true;
        return this;
    }

    public BookingBuilder airportPickup() {
        this.airportPickup = true;
        return this;
    }

    public BookingBuilder lateCheckout() {
        this.lateCheckout = true;
        return this;
    }

    public BookingBuilder specialRequests(String text) {
        this.specialRequests = (text == null || text.isBlank()) ? null : text.trim();
        return this;
    }

    public Booking build() {
        if (guest == null) {
            throw new InvalidBookingException("A booking needs a guest.");
        }
        if (room == null) {
            throw new InvalidBookingException("A booking needs a room.");
        }
        DateRange dates = new DateRange(checkIn, checkOut);
        return new Booking(guest, room, dates, extraBed, airportPickup, lateCheckout,
                specialRequests, new PendingState());
    }
}
