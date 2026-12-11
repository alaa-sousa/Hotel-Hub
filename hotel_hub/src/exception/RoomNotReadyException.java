package exception;

/** Thrown when a guest tries to check into a room that is DIRTY or under MAINTENANCE. */
public class RoomNotReadyException extends RuntimeException {
    public RoomNotReadyException(int roomNumber, String status) {
        super("Room " + roomNumber + " is " + status + " and cannot be checked into.");
    }
}
