package factory;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import exception.HotelException;

public class RoomFactoryRegistry {

    private final Map<String, RoomFactory> factories = new HashMap<>();

    public void register(String type, RoomFactory factory) {
        factories.put(type.trim().toUpperCase(Locale.ROOT), factory);
    }

    public RoomFactory get(String type) {
        RoomFactory factory = factories.get(type.trim().toUpperCase(Locale.ROOT));
        if (factory == null) {
            throw new HotelException("Unknown room type: " + type);
        }
        return factory;
    }
}
