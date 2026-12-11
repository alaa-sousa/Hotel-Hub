package service;

import java.math.BigDecimal;
import java.time.YearMonth;

import model.Money;

public record MonthlyReport(YearMonth month,
                            int roomCount,
                            int bookedRoomNights,
                            int availableRoomNights,
                            BigDecimal occupancyRate,
                            Money bookingTotals,
                            Money refunds,
                            Money revenue) {

    public String toText() {
        return "===== HotelHub monthly report: " + month + " =====\n"
                + "Rooms:                 " + roomCount + "\n"
                + "Booked room-nights:    " + bookedRoomNights + " / " + availableRoomNights + "\n"
                + "Occupancy rate:        " + occupancyRate + " %\n"
                + "Booking totals:        " + bookingTotals + "\n"
                + "Refunds:             - " + refunds + "\n"
                + "Revenue:               " + revenue + "\n";
    }
}
