package notification;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import model.BookingStatus;

/**
 * OBSERVER pattern - the SUBJECT.
 * Keeps the list of observers and sends every event to them.
 * The booking/service never knows which concrete observers exist.
 */
public class EventPublisher {

    // observers that want every event (email, sms, audit log)
    private final List<BookingObserver> allEvents = new ArrayList<>();

    // observers that want only one status (housekeeping wants only CHECKED_OUT)
    private final Map<BookingStatus, List<BookingObserver>> byStatus = new EnumMap<>(BookingStatus.class);

    /** Listen to every event. */
    public void subscribe(BookingObserver observer) {
        allEvents.add(observer);
    }

    /** Listen only to events where the booking moves INTO this status. */
    public void subscribe(BookingStatus status, BookingObserver observer) {
        byStatus.computeIfAbsent(status, s -> new ArrayList<>()).add(observer);
    }

    public void unsubscribe(BookingObserver observer) {
        allEvents.remove(observer);
        for (List<BookingObserver> list : byStatus.values()) {
            list.remove(observer);
        }
    }

    /** Send the event. The map picks who gets it, so there is no if/switch on the status. */
    public void publish(BookingEvent event) {
        for (BookingObserver observer : allEvents) {
            observer.update(event);
        }
        for (BookingObserver observer : byStatus.getOrDefault(event.newStatus(), List.of())) {
            observer.update(event);
        }
    }
}
