package ui;

import java.time.Clock;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Scanner;

import command.CommandHistory;
import model.Booking;
import model.BookingStatus;
import model.HousekeepingTask;
import notification.AuditLog;
import notification.AuditLogNotifier;
import notification.EmailNotifier;
import notification.EventPublisher;
import notification.HousekeepingNotifier;
import notification.SmsNotifier;
import payment.GlobalPayAdapter;
import payment.PayFastAdapter;
import payment.PaymentProcessor;
import payment.PaymentStrategy;
import refund.RefundService;
import repository.InMemoryRepository;
import repository.Repository;
import service.BookingService;
import service.HousekeepingService;

/**
 * COMPOSITION ROOT: the only place that creates concrete objects and connects them.
 * Everything else receives its dependencies through the constructor.
 */
public class Main {

    public static void main(String[] args) {
        Clock clock = Clock.systemDefaultZone();
        Scanner scanner = new Scanner(System.in);

        // --- notifications (Observer) ---
        AuditLog auditLog = new AuditLog(clock);
        EventPublisher publisher = new EventPublisher();
        publisher.subscribe(new EmailNotifier());
        publisher.subscribe(new SmsNotifier());
        publisher.subscribe(new AuditLogNotifier(auditLog));
        publisher.subscribe(BookingStatus.CHECKED_OUT, new HousekeepingNotifier());

        // --- repositories (in memory) ---
        Repository<Booking, String> bookingRepository = new InMemoryRepository<>(Booking::getId);
        Repository<HousekeepingTask, String> taskRepository = new InMemoryRepository<>(HousekeepingTask::getId);
        // TODO (person A): room repository filled by RoomFactory from rooms.txt

        // --- payment (Adapter) : provider chosen by configuration, switchable by the manager ---
        Map<String, PaymentStrategy> providers = new LinkedHashMap<>();
        providers.put("1", new PayFastAdapter());
        providers.put("2", new GlobalPayAdapter());
        PaymentProcessor paymentProcessor = new PaymentProcessor(providers.get("1"));
        RefundService refundService = new RefundService(paymentProcessor);

        // TODO (person B): pricing policy holder passed to BookingBuilder

        // --- services ---
        HousekeepingService housekeepingService = new HousekeepingService(taskRepository);
        BookingService bookingService = new BookingService(bookingRepository, paymentProcessor,
                refundService, housekeepingService, publisher, clock);

        // --- commands (Command) ---
        CommandHistory history = new CommandHistory(auditLog);

        // --- user interface ---
        ConsoleMenu menu = new ConsoleMenu(
                scanner,
                new ReceptionistMenu(scanner, history, bookingService, housekeepingService),
                new HousekeepingMenu(scanner, housekeepingService),
                new ManagerMenu(scanner, auditLog, paymentProcessor, providers));
        menu.start();
    }
}
