package notification;

import model.BookingStatus;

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
