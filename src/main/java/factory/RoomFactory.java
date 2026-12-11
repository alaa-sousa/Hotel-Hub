package factory;

import model.Room;
import model.RoomStatus;

public interface RoomFactory {
    Room create(int number, RoomStatus status);
}
