package service;

import java.util.List;

import exception.RoomNotFoundException;
import model.Room;
import repository.Repository;

public class RoomService {

    private final Repository<Room, Integer> roomRepository;

    public RoomService(Repository<Room, Integer> roomRepository) {
        this.roomRepository = roomRepository;
    }

    public Room getRoom(int number) {
        return roomRepository.findById(number).orElseThrow(() -> new RoomNotFoundException(number));
    }

    public List<Room> getAllRooms() {
        return roomRepository.findAll();
    }
}
