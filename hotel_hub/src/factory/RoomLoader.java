package factory;

import exception.HotelException;
import model.Room;
import model.RoomStatus;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class RoomLoader {
	private final RoomFactoryRegistry registry;

    public RoomLoader(RoomFactoryRegistry registry) { this.registry = registry; }

    public List<Room> load(String path) {
        List<String> lines;
        try {
            lines = Files.readAllLines(Path.of(path));
        } catch (IOException e) {
            throw new HotelException("Cannot read rooms file '" + path + "': " + e.getMessage());
        }
        List<Room> rooms = new ArrayList<>();
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.isEmpty() || line.startsWith("#")) continue;
            rooms.add(parse(line, i + 1));
        }
        return List.copyOf(rooms);
    }

    private Room parse(String line, int lineNumber) {
        String[] p = line.split(";");
        if (p.length < 2) throw new HotelException("rooms.txt line " + lineNumber + ": bad format");
        try {
            int number = Integer.parseInt(p[1].trim());
            RoomStatus status = p.length > 2
                    ? RoomStatus.valueOf(p[2].trim().toUpperCase())
                    : RoomStatus.AVAILABLE;
            return registry.get(p[0]).create(number, status);
        } catch (IllegalArgumentException e) {
            throw new HotelException("rooms.txt line " + lineNumber + ": " + e.getMessage());
        }
    }
}
