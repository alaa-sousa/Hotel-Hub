package factory;

import model.Room;
import model.RoomStatus;
import model.SingleRoom;

public class SingleRoomFactory implements RoomFactory {

    @Override
    public Room create(int number, RoomStatus status) {
        return new SingleRoom(number, status);
    }
}
