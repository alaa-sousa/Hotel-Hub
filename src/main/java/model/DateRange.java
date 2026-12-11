package model;

import exception.InvalidDateRangeException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

public final class DateRange {

    private final LocalDate checkIn;
    private final LocalDate checkOut;

    public DateRange(LocalDate checkIn, LocalDate checkOut) {
        if (checkIn == null || checkOut == null) {
            throw new InvalidDateRangeException("Check-in and check-out dates are required.");
        }
        if (!checkOut.isAfter(checkIn)) {
            throw new InvalidDateRangeException("Check-out (" + checkOut + ") must be after check-in (" + checkIn + ").");
        }
        this.checkIn = checkIn;
        this.checkOut = checkOut;
    }

    public int nights() {
        return (int) ChronoUnit.DAYS.between(checkIn, checkOut);
    }

    public boolean overlaps(DateRange other) {
        return checkIn.isBefore(other.checkOut) && other.checkIn.isBefore(checkOut);
    }

    public int nightsBetween(LocalDate from, LocalDate to) {
        LocalDate start = checkIn.isAfter(from) ? checkIn : from;
        LocalDate end = checkOut.isBefore(to) ? checkOut : to;
        if (!end.isAfter(start)) {
            return 0;
        }
        return (int) ChronoUnit.DAYS.between(start, end);
    }

    public LocalDate getCheckIn() {
        return checkIn;
    }

    public LocalDate getCheckOut() {
        return checkOut;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        DateRange other = (DateRange) o;
        return checkIn.equals(other.checkIn) && checkOut.equals(other.checkOut);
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
