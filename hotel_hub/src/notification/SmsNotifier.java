package notification;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** OBSERVER: sends an SMS, but only if the guest has a phone number (scenario L7). */
public class SmsNotifier implements BookingObserver {

    private final List<String> sentSms = new ArrayList<>();

    @Override
    public void update(BookingEvent event) {
        if (!event.hasPhone()) {
            return; // no phone number -> no SMS
        }
        String message = "To " + event.guestPhone() + ": booking #" + event.bookingId()
                + " is now " + event.newStatus() + ".";
        sentSms.add(message);
        System.out.println("[SMS] " + message);
    }

    public List<String> getSentSms() {
        return Collections.unmodifiableList(sentSms);
    }
}
