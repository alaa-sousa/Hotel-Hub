package ui;

import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;
import java.util.function.Consumer;

import exception.HotelException;
import notification.AuditLog;
import payment.PaymentGatewaySelector;
import pricing.PricingPolicy;
import pricing.PricingService;
import service.MonthlyReport;
import service.ReportService;

public class ManagerMenu {

    private final Scanner scanner;
    private final AuditLog auditLog;
    private final PricingService pricingService;
    private final List<PricingPolicy> policies;
    private final PaymentGatewaySelector gatewaySelector;
    private final ReportService reportService;
    private final Clock clock;
    private final Consumer<LocalDate> dateChanger;
    private final Runnable acceptanceScenarios;

    public ManagerMenu(Scanner scanner, AuditLog auditLog, PricingService pricingService,
                       List<PricingPolicy> policies, PaymentGatewaySelector gatewaySelector,
                       ReportService reportService, Clock clock, Consumer<LocalDate> dateChanger,
                       Runnable acceptanceScenarios) {
        this.scanner = scanner;
        this.auditLog = auditLog;
        this.pricingService = pricingService;
        this.policies = policies;
        this.gatewaySelector = gatewaySelector;
        this.reportService = reportService;
        this.clock = clock;
        this.dateChanger = dateChanger;
        this.acceptanceScenarios = acceptanceScenarios;
    }

    public void show() {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("--- Manager ---   policy: " + pricingService.getPolicy().name()
                    + " | provider: " + gatewaySelector.active().name() + " | today: " + LocalDate.now(clock));
            System.out.println("1) Switch pricing policy");
            System.out.println("2) Switch payment provider");
            System.out.println("3) Monthly report (console + text file)");
            System.out.println("4) Show audit log");
            System.out.println("5) Run acceptance scenarios");
            System.out.println("6) Set today's date (demo)");
            System.out.println("0) Back");
            String choice = MenuInput.readLine(scanner, "Choose: ");
            try {
                switch (choice) {
                    case "1" -> switchPolicy();
                    case "2" -> switchProvider();
                    case "3" -> monthlyReport();
                    case "4" -> showAuditLog();
                    case "5" -> acceptanceScenarios.run();
                    case "6" -> setToday();
                    case "0" -> back = true;
                    default -> System.out.println("Invalid choice.");
                }
            } catch (HotelException | NumberFormatException | DateTimeParseException e) {
                System.out.println("ERROR: " + e.getMessage());
            }
        }
    }

    private void switchPolicy() {
        for (int i = 0; i < policies.size(); i++) {
            System.out.println((i + 1) + ") " + policies.get(i).name());
        }
        int index = Integer.parseInt(MenuInput.readLine(scanner, "Choose: ")) - 1;
        if (index < 0 || index >= policies.size()) {
            System.out.println("Invalid choice.");
            return;
        }
        pricingService.setPolicy(policies.get(index));
        auditLog.record("Manager switched pricing policy to " + policies.get(index).name());
        System.out.println("Pricing policy is now " + policies.get(index).name()
                + ". New bookings use it; existing bookings keep their price.");
    }

    private void switchProvider() {
        System.out.println("Available providers: " + gatewaySelector.names());
        String name = MenuInput.readLine(scanner, "Provider name: ");
        gatewaySelector.switchTo(name);
        auditLog.record("Manager switched payment provider to " + gatewaySelector.active().name());
        System.out.println("Provider is now " + gatewaySelector.active().name() + ".");
    }

    private void monthlyReport() {
        YearMonth month = YearMonth.parse(MenuInput.readLine(scanner, "Month (yyyy-mm): "));
        MonthlyReport report = reportService.monthly(month);
        System.out.println(report.toText());
        Path file = reportService.export(report, Path.of("."));
        System.out.println("Exported to " + file.toAbsolutePath().normalize());
    }

    private void showAuditLog() {
        if (auditLog.size() == 0) {
            System.out.println("(audit log is empty)");
        }
        for (String entry : auditLog.getEntries()) {
            System.out.println(entry);
        }
    }

    private void setToday() {
        LocalDate date = LocalDate.parse(MenuInput.readLine(scanner, "New date (yyyy-mm-dd): "));
        dateChanger.accept(date);
        auditLog.record("Demo date set to " + date);
        System.out.println("Today is now " + date + ".");
    }
}
