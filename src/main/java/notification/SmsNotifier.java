package notification;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SmsNotifier implements BookingObserver {

    private final List<String> sentSms = new ArrayList<>();

    @Override
    public void update(BookingEvent event) {
        if (!event.hasPhone()) {
            return;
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
