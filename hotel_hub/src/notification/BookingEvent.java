package notification;

import model.BookingStatus;

/**
 * What happened to a booking. The service creates one of these every time
 * a booking changes state, and the EventPublisher sends it to all observers.
 *
 * It carries plain data only, so observers do not depend on the Booking class.
 * guestPhone is null when the guest has no phone number.
 * oldStatus is null when the booking was just created.
 */
public record BookingEvent(String bookingId,
                           String guestName,
                           String guestEmail,
                           String guestPhone,
                           int roomNumber,
                           BookingStatus oldStatus,
                           BookingStatus newStatus) {

    public boolean hasPhone() {
        return guestPhone != null && !guestPhone.isBlank();
    }
}
