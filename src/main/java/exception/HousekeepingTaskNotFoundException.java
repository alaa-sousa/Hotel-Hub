package exception;

public class HousekeepingTaskNotFoundException extends HotelException {
    public HousekeepingTaskNotFoundException(int roomNumber) {
        super("No open cleaning task for room " + roomNumber + ".");
    }
}
