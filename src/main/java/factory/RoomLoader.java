package factory;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import exception.HotelException;
import model.Room;
import model.RoomStatus;

public class RoomLoader {

    private final RoomFactoryRegistry registry;

    public RoomLoader(RoomFactoryRegistry registry) {
        this.registry = registry;
    }

    public List<Room> load(List<String> lines) {
        List<Room> rooms = new ArrayList<>();
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            rooms.add(parse(line, i + 1));
        }
        return List.copyOf(rooms);
    }

    private Room parse(String line, int lineNumber) {
        String[] parts = line.split(";");
        if (parts.length < 2) {
            throw new HotelException("rooms.txt line " + lineNumber + ": expected TYPE;NUMBER[;STATUS]");
        }
        try {
            int number = Integer.parseInt(parts[1].trim());
            RoomStatus status = RoomStatus.AVAILABLE;
            if (parts.length > 2) {
                status = RoomStatus.valueOf(parts[2].trim().toUpperCase(Locale.ROOT));
            }
            return registry.get(parts[0]).create(number, status);
        } catch (IllegalArgumentException e) {
            throw new HotelException("rooms.txt line " + lineNumber + ": " + e.getMessage());
        }
    }
}
