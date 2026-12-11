package notification;

public class AuditLogNotifier implements BookingObserver {

    private final AuditLog auditLog;

    public AuditLogNotifier(AuditLog auditLog) {
        this.auditLog = auditLog;
    }

    @Override
    public void update(BookingEvent event) {
        String from = (event.oldStatus() == null) ? "NEW" : event.oldStatus().name();
        auditLog.record("Booking #" + event.bookingId() + " (room " + event.roomNumber() + "): "
                + from + " -> " + event.newStatus());
    }
}
