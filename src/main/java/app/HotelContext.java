package app;

import java.time.Clock;
import java.util.List;
import java.util.Map;

import com.thirdparty.GlobalPayGateway;
import com.thirdparty.PayFastClient;

import command.CommandHistory;
import factory.DoubleRoomFactory;
import factory.RoomFactoryRegistry;
import factory.RoomLoader;
import factory.SingleRoomFactory;
import factory.SuiteRoomFactory;
import model.Booking;
import model.BookingStatus;
import model.Guest;
import model.HousekeepingTask;
import model.MembershipLevel;
import model.Room;
import notification.AuditLog;
import notification.AuditLogNotifier;
import notification.EmailNotifier;
import notification.EventPublisher;
import notification.HousekeepingNotifier;
import notification.SmsNotifier;
import payment.GlobalPayAdapter;
import payment.PayFastAdapter;
import payment.PaymentGateway;
import payment.PaymentGatewaySelector;
import pricing.PricingPolicy;
import pricing.PricingService;
import pricing.RamadanOfferPolicy;
import pricing.StandardPricingPolicy;
import refund.DaysBeforeCheckInRefundPolicy;
import refund.FullRefundPolicy;
import refund.RefundService;
import repository.InMemoryRepository;
import repository.Repository;
import service.BookingService;
import service.GuestService;
import service.HousekeepingService;
import service.ReportService;
import service.RoomService;

public class HotelContext {

    private final Clock clock;
    private final AuditLog auditLog;
    private final EmailNotifier emailNotifier = new EmailNotifier();
    private final SmsNotifier smsNotifier = new SmsNotifier();
    private final HousekeepingNotifier housekeepingNotifier = new HousekeepingNotifier();

    private final List<PricingPolicy> pricingPolicies = List.of(new StandardPricingPolicy(), new RamadanOfferPolicy());
    private final PricingService pricingService;
    private final PaymentGatewaySelector gatewaySelector;

    private final RoomService roomService;
    private final GuestService guestService;
    private final HousekeepingService housekeepingService;
    private final BookingService bookingService;
    private final ReportService reportService;
    private final CommandHistory commandHistory;

    public HotelContext(Clock clock, List<String> roomLines, String paymentProvider, String currency) {
        this.clock = clock;

        auditLog = new AuditLog(clock);
        EventPublisher publisher = new EventPublisher();
        publisher.subscribe(emailNotifier);
        publisher.subscribe(smsNotifier);
        publisher.subscribe(new AuditLogNotifier(auditLog));
        publisher.subscribe(BookingStatus.CHECKED_OUT, housekeepingNotifier);

        RoomFactoryRegistry registry = new RoomFactoryRegistry();
        registry.register("SINGLE", new SingleRoomFactory());
        registry.register("DOUBLE", new DoubleRoomFactory());
        registry.register("SUITE", new SuiteRoomFactory());
        Repository<Room, Integer> roomRepository = new InMemoryRepository<>(Room::getNumber);
        for (Room room : new RoomLoader(registry).load(roomLines)) {
            roomRepository.save(room);
        }

        Repository<Booking, String> bookingRepository = new InMemoryRepository<>(Booking::getId);
        Repository<Guest, String> guestRepository = new InMemoryRepository<>(Guest::getId);
        Repository<HousekeepingTask, String> taskRepository = new InMemoryRepository<>(HousekeepingTask::getId);

        pricingService = new PricingService(pricingPolicies.get(0));
        RefundService refundService = new RefundService(
                Map.of(MembershipLevel.GOLD, new FullRefundPolicy()),
                new DaysBeforeCheckInRefundPolicy(),
                clock);

        List<PaymentGateway> gateways = List.of(
                new PayFastAdapter(new PayFastClient(), "demo-merchant-key", currency),
                new GlobalPayAdapter(new GlobalPayGateway(), "demo-api-token", currency));
        gatewaySelector = new PaymentGatewaySelector(gateways, paymentProvider);

        roomService = new RoomService(roomRepository);
        guestService = new GuestService(guestRepository);
        housekeepingService = new HousekeepingService(taskRepository);
        bookingService = new BookingService(bookingRepository, pricingService, gatewaySelector,
                refundService, housekeepingService, publisher, clock);
        reportService = new ReportService(bookingRepository, roomRepository);

        commandHistory = new CommandHistory(auditLog);
    }

    public Clock clock() { return clock; }
    public AuditLog auditLog() { return auditLog; }
    public EmailNotifier emailNotifier() { return emailNotifier; }
    public SmsNotifier smsNotifier() { return smsNotifier; }
    public HousekeepingNotifier housekeepingNotifier() { return housekeepingNotifier; }
    public List<PricingPolicy> pricingPolicies() { return pricingPolicies; }
    public PricingService pricingService() { return pricingService; }
    public PaymentGatewaySelector gatewaySelector() { return gatewaySelector; }
    public RoomService roomService() { return roomService; }
    public GuestService guestService() { return guestService; }
    public HousekeepingService housekeepingService() { return housekeepingService; }
    public BookingService bookingService() { return bookingService; }
    public ReportService reportService() { return reportService; }
    public CommandHistory commandHistory() { return commandHistory; }
}
