package notification;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** OBSERVER: sends an email to the guest on every booking event (simulated with the console). */
public class EmailNotifier implements BookingObserver {

    private final List<String> sentEmails = new ArrayList<>();

    @Override
    public void update(BookingEvent event) {
        String message = "To " + event.guestEmail() + ": Dear " + event.guestName()
                + ", your booking #" + event.bookingId() + " is now " + event.newStatus() + ".";
        sentEmails.add(message);
        System.out.println("[EMAIL] " + message);
    }

    public List<String> getSentEmails() {
        return Collections.unmodifiableList(sentEmails);
    }
}
