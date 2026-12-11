package notification;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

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
