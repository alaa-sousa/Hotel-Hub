package factory;

import model.DoubleRoom;
import model.Room;
import model.RoomStatus;

public class DoubleRoomFactory implements RoomFactory {

    @Override
    public Room create(int number, RoomStatus status) {
        return new DoubleRoom(number, status);
    }
}
