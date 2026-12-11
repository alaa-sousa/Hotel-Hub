package builder;

import exception.HotelException;
import exception.RoomNotAvailableException;
import model.Booking;
import model.DateRange;
import model.Guest;
import model.Room;
import state.PendingState;

public class BookingBuilder {
	private Guest guest;
    private Room room;
    private DateRange dates;
    private boolean extraBed;
    private boolean airportPickup;
    private boolean lateCheckout;
    private String specialRequests;

    public BookingBuilder guest(Guest guest) { 
    	this.guest = guest; return this; 
    }
    
    public BookingBuilder room(Room room) { 
    	this.room = room; return this; 
    }
    
    public BookingBuilder dates(DateRange dates) { 
    	this.dates = dates; return this; 
    }
    
    public BookingBuilder extraBed() { 
    	this.extraBed = true; return this; 
    }
    
    public BookingBuilder airportPickup() { 
    	this.airportPickup = true; return this; 
    }
    
    public BookingBuilder lateCheckout() { 
    	this.lateCheckout = true; return this; 
    }
    
    public BookingBuilder specialRequests(String text) { 
    	this.specialRequests = text; return this; 
    }

    public Booking build() {
        if (guest == null) throw new HotelException("A booking needs a guest");
        if (room == null) throw new HotelException("A booking needs a room");
        if (dates == null) throw new HotelException("A booking needs check-in and check-out dates");
        if (!room.isBookable()) {
            throw new RoomNotAvailableException("Room " + room.getNumber() + " is under maintenance and cannot be booked");
        }
        return new Booking(guest, room, dates, extraBed, airportPickup, lateCheckout, specialRequests, new PendingState());
    }
}
