package notification;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import model.BookingStatus;

public class EventPublisher {

    private final List<BookingObserver> allEvents = new ArrayList<>();

    private final Map<BookingStatus, List<BookingObserver>> byStatus = new EnumMap<>(BookingStatus.class);

    public void subscribe(BookingObserver observer) {
        allEvents.add(observer);
    }

    public void subscribe(BookingStatus status, BookingObserver observer) {
        byStatus.computeIfAbsent(status, s -> new ArrayList<>()).add(observer);
    }

    public void unsubscribe(BookingObserver observer) {
        allEvents.remove(observer);
        for (List<BookingObserver> list : byStatus.values()) {
            list.remove(observer);
        }
    }

    public void publish(BookingEvent event) {
        for (BookingObserver observer : allEvents) {
            observer.update(event);
        }
        for (BookingObserver observer : byStatus.getOrDefault(event.newStatus(), List.of())) {
            observer.update(event);
        }
    }
}
