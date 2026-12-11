package notification;

/** OBSERVER pattern: anything that wants to hear about booking events implements this. */
public interface BookingObserver {
    void update(BookingEvent event);
}
