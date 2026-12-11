package model;

import exception.InvalidDateRangeException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

public final class DateRange {
	private final LocalDate checkIn;
	private final LocalDate checkOut;
	
	public DateRange(LocalDate checkIn, LocalDate checkOut) {
		this.checkIn = Objects.requireNonNull(checkIn, "checkIn");
		this.checkOut = Objects.requireNonNull(checkOut, "checkOut");
		if (!checkOut.isAfter(checkIn)) {
			throw new InvalidDateRangeException("Check-out date must be before check-in");
		}
	}
	
	public int nights() {
		return (int) ChronoUnit.DAYS.between(checkIn, checkOut);
	}
	
	public boolean overlaps(DateRange other) {
		return checkIn.isBefore(other.checkOut) && other.checkIn.isBefore(checkOut);
	}
	
	public LocalDate getCheckIn() {
		return checkIn;
	}
	
	public LocalDate getCheckOut() {
		return checkOut;
	}
	
	@Override
	public boolean equals(Object o) {
		return o instanceof DateRange d && checkIn.equals(d.checkIn) && checkOut.equals(d.checkOut);
	}
	
	@Override
	public int hashCode() {
		return Objects.hash(checkIn, checkOut);
	}
	
	@Override
	public String toString() {
		return checkIn + " -> " + checkOut;
	}

}
