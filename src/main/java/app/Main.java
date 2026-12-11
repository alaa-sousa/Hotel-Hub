package app;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Scanner;

import ui.ConsoleMenu;
import ui.HousekeepingMenu;
import ui.ManagerMenu;
import ui.ReceptionistMenu;

public class Main {

    public static void main(String[] args) {
        AppConfig config = AppConfig.load("hotelhub.properties");
        List<String> roomLines = AppConfig.readLines(config.get("rooms.file", "rooms.txt"));

        ManualClock clock = new ManualClock(LocalDate.now(Clock.systemDefaultZone()), ZoneId.systemDefault());
        HotelContext hotel = new HotelContext(clock, roomLines,
                config.get("payment.provider", "PayFast"),
                config.get("payment.currency", "USD"));
        AcceptanceScenarios scenarios = new AcceptanceScenarios(roomLines);

        Scanner scanner = new Scanner(System.in);
        ReceptionistMenu receptionist = new ReceptionistMenu(scanner, hotel.commandHistory(),
                hotel.bookingService(), hotel.housekeepingService(), hotel.guestService(), hotel.roomService());
        HousekeepingMenu housekeeping = new HousekeepingMenu(scanner, hotel.housekeepingService());
        ManagerMenu manager = new ManagerMenu(scanner, hotel.auditLog(), hotel.pricingService(),
                hotel.pricingPolicies(), hotel.gatewaySelector(), hotel.reportService(),
                clock, clock::setDate, scenarios::runAndPrint);

        new ConsoleMenu(scanner, clock, receptionist, housekeeping, manager).start();
    }
}
