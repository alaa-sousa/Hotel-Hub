package ui;

import java.util.Scanner;

/**
 * Main console menu: the user picks a role, then gets that role's menu.
 * Each role menu is its own class (one responsibility each).
 */
public class ConsoleMenu {

    private final Scanner scanner;
    private final ReceptionistMenu receptionistMenu;
    private final HousekeepingMenu housekeepingMenu;
    private final ManagerMenu managerMenu;

    public ConsoleMenu(Scanner scanner,
                       ReceptionistMenu receptionistMenu,
                       HousekeepingMenu housekeepingMenu,
                       ManagerMenu managerMenu) {
        this.scanner = scanner;
        this.receptionistMenu = receptionistMenu;
        this.housekeepingMenu = housekeepingMenu;
        this.managerMenu = managerMenu;
    }

    public void start() {
        boolean running = true;
        while (running) {
            System.out.println();
            System.out.println("===== HotelHub =====");
            System.out.println("1) Receptionist");
            System.out.println("2) Housekeeping");
            System.out.println("3) Manager");
            System.out.println("0) Exit");
            String choice = MenuInput.readLine(scanner, "Choose: ");
            switch (choice) {   // switch on the user's menu choice (allowed), not on a room type or status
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
