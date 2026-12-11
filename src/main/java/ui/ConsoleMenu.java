package ui;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Scanner;

public class ConsoleMenu {

    private final Scanner scanner;
    private final Clock clock;
    private final ReceptionistMenu receptionistMenu;
    private final HousekeepingMenu housekeepingMenu;
    private final ManagerMenu managerMenu;

    public ConsoleMenu(Scanner scanner, Clock clock, ReceptionistMenu receptionistMenu,
                       HousekeepingMenu housekeepingMenu, ManagerMenu managerMenu) {
        this.scanner = scanner;
        this.clock = clock;
        this.receptionistMenu = receptionistMenu;
        this.housekeepingMenu = housekeepingMenu;
        this.managerMenu = managerMenu;
    }

    public void start() {
        boolean running = true;
        while (running) {
            System.out.println();
            System.out.println("===== HotelHub - Nablus Grand Hotel =====   today: " + LocalDate.now(clock));
            System.out.println("1) Receptionist");
            System.out.println("2) Housekeeping");
            System.out.println("3) Manager");
            System.out.println("0) Exit");
            String choice = MenuInput.readLine(scanner, "Choose: ");
            switch (choice) {
                case "1" -> receptionistMenu.show();
                case "2" -> housekeepingMenu.show();
                case "3" -> managerMenu.show();
                case "0" -> running = false;
                default -> System.out.println("Invalid choice.");
            }
        }
        System.out.println("Goodbye.");
    }
}
