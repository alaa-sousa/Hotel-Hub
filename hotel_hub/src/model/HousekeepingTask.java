package model;

import java.util.Objects;

public class HousekeepingTask {
	private int id;
	private final Room room;
	private final Booking booking;
	private boolean completed;
	
	public HousekeepingTask(Room room, Booking booking) {
		this.room = Objects.requireNonNull(room, "room");
		this.booking = Objects.requireNonNull(booking, "booking");
	}
	
	public void assignId(int id) {
		if (this.id != 0) {
			throw new IllegalStateException("Task id already assigned");
		}
		this.id = id;
	}
	
	public void complete() {
		completed = true;
	}
	
	public int getId() {
		return id;
	}
	
	public Room getRoom() {
		return room;
	}
	
	public Booking getBooking() {
		return booking;
	}
	
	public boolean isCompleted() {
		return completed;
	}
}
