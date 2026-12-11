package ui;

import java.util.Scanner;

import exception.HotelException;
import model.HousekeepingTask;
import service.HousekeepingService;

public class HousekeepingMenu {

    private final Scanner scanner;
    private final HousekeepingService housekeepingService;

    public HousekeepingMenu(Scanner scanner, HousekeepingService housekeepingService) {
        this.scanner = scanner;
        this.housekeepingService = housekeepingService;
    }

    public void show() {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("--- Housekeeping ---");
            System.out.println("1) List my tasks");
            System.out.println("2) Mark room as cleaned");
            System.out.println("0) Back");
            String choice = MenuInput.readLine(scanner, "Choose: ");
            try {
                switch (choice) {
                    case "1" -> listTasks();
                    case "2" -> {
                        int room = Integer.parseInt(MenuInput.readLine(scanner, "Room number: "));
                        housekeepingService.markRoomCleaned(room);
                        System.out.println("Room " + room + " is AVAILABLE. Task completed.");
                    }
                    case "0" -> back = true;
                    default -> System.out.println("Invalid choice.");
                }
            } catch (NumberFormatException e) {
                System.out.println("ERROR: please enter a number.");
            } catch (HotelException e) {
                System.out.println("ERROR: " + e.getMessage());
            }
        }
    }

    private void listTasks() {
        if (housekeepingService.getOpenTasks().isEmpty()) {
            System.out.println("(no open tasks)");
        }
        for (HousekeepingTask task : housekeepingService.getOpenTasks()) {
            System.out.println(task.getId() + ": clean room " + task.getRoom().getNumber()
                    + " (booking " + task.getBookingId() + ")");
        }
    }
}
