package service;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.YearMonth;

import exception.HotelException;
import model.Booking;
import model.Money;
import model.Room;
import repository.Repository;

public class ReportService {

    private final Repository<Booking, String> bookingRepository;
    private final Repository<Room, Integer> roomRepository;

    public ReportService(Repository<Booking, String> bookingRepository, Repository<Room, Integer> roomRepository) {
        this.bookingRepository = bookingRepository;
        this.roomRepository = roomRepository;
    }

    public MonthlyReport monthly(YearMonth month) {
        LocalDate first = month.atDay(1);
        LocalDate afterLast = month.plusMonths(1).atDay(1);

        int bookedNights = 0;
        Money totals = Money.ZERO;
        Money refunds = Money.ZERO;

        for (Booking booking : bookingRepository.findAll()) {
            boolean checksInThisMonth = YearMonth.from(booking.getDates().getCheckIn()).equals(month);
            if (booking.countsAsRevenue()) {
                bookedNights += booking.getDates().nightsBetween(first, afterLast);
                if (checksInThisMonth) {
                    totals = totals.add(booking.getTotal());
                }
            }
            if (checksInThisMonth) {
                refunds = refunds.add(booking.getRefund());
            }
        }

        int roomCount = roomRepository.count();
        int availableNights = roomCount * month.lengthOfMonth();
        BigDecimal occupancy = BigDecimal.ZERO.setScale(2);
        if (availableNights > 0) {
            occupancy = BigDecimal.valueOf(bookedNights)
                    .multiply(BigDecimal.valueOf(100))
                    .divide(BigDecimal.valueOf(availableNights), 2, RoundingMode.HALF_UP);
        }
        return new MonthlyReport(month, roomCount, bookedNights, availableNights, occupancy,
                totals, refunds, totals.subtract(refunds));
    }

    public Path export(MonthlyReport report, Path folder) {
        Path file = folder.resolve("report-" + report.month() + ".txt");
        try {
            Files.writeString(file, report.toText());
        } catch (IOException e) {
            throw new HotelException("Could not write the report file: " + e.getMessage());
        }
        return file;
    }
}
