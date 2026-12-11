package exception;

public class RoomNotReadyException extends HotelException {
    public RoomNotReadyException(int roomNumber, String status) {
        super("Room " + roomNumber + " is " + status + " and cannot be checked into until it is cleaned.");
    }
}
