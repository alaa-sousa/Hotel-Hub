package notification;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * OBSERVER: tells housekeeping that a room was checked out and needs cleaning.
 * In Main it is subscribed ONLY to CHECKED_OUT, so it has no if on the status.
 * (Creating the actual HousekeepingTask is done by the service, so undo can remove it.)
 */
public class HousekeepingNotifier implements BookingObserver {

    private final List<String> messages = new ArrayList<>();

    @Override
    public void update(BookingEvent event) {
        String message = "Room " + event.roomNumber() + " was checked out (booking #"
                + event.bookingId() + "). Please clean it.";
        messages.add(message);
        System.out.println("[HOUSEKEEPING] " + message);
    }

    public List<String> getMessages() {
        return Collections.unmodifiableList(messages);
    }
}
