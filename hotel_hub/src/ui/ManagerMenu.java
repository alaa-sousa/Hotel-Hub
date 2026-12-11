package ui;

import java.util.Map;
import java.util.Scanner;

import notification.AuditLog;
import payment.PaymentProcessor;
import payment.PaymentStrategy;

/**
 * Manager menu: switch payment provider, show audit log.
 * TODO: switch pricing policy (person B), monthly report, run acceptance scenarios.
 */
public class ManagerMenu {

    private final Scanner scanner;
    private final AuditLog auditLog;
    private final PaymentProcessor paymentProcessor;
    private final Map<String, PaymentStrategy> providers;   // menu key -> provider (filled in Main)

    public ManagerMenu(Scanner scanner, AuditLog auditLog,
                       PaymentProcessor paymentProcessor, Map<String, PaymentStrategy> providers) {
        this.scanner = scanner;
        this.auditLog = auditLog;
        this.paymentProcessor = paymentProcessor;
        this.providers = providers;
    }

    public void show() {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("--- Manager ---");
            System.out.println("1) Switch pricing policy     (TODO)");
            System.out.println("2) Switch payment provider");
            System.out.println("3) Monthly report            (TODO)");
            System.out.println("4) Show audit log");
            System.out.println("5) Run acceptance scenarios  (TODO)");
            System.out.println("0) Back");
            String choice = MenuInput.readLine(scanner, "Choose: ");
            switch (choice) {
                case "2" -> switchProvider();
                case "4" -> showAuditLog();
                case "0" -> back = true;
                case "1", "3", "5" -> System.out.println("Not available yet.");
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    /** No if/switch on the provider: the map gives the object directly. */
    private void switchProvider() {
        System.out.println("Current provider: " + paymentProcessor.getStrategy().getName());
        for (Map.Entry<String, PaymentStrategy> entry : providers.entrySet()) {
            System.out.println(entry.getKey() + ") " + entry.getValue().getName());
        }
        PaymentStrategy chosen = providers.get(MenuInput.readLine(scanner, "Choose: "));
        if (chosen == null) {
            System.out.println("Invalid choice.");
            return;
        }
        paymentProcessor.setStrategy(chosen);
        auditLog.record("Manager switched payment provider to " + chosen.getName());
        System.out.println("Provider is now " + chosen.getName() + ".");
    }

    private void showAuditLog() {
        if (auditLog.size() == 0) {
            System.out.println("(audit log is empty)");
        }
        for (String entry : auditLog.getEntries()) {
            System.out.println(entry);
        }
    }
}
