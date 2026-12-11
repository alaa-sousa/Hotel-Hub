package exception;

public class RoomNotFoundException extends HotelException {
    public RoomNotFoundException(int roomNumber) {
        super("Room " + roomNumber + " does not exist.");
    }
}
