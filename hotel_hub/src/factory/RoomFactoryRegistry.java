package factory;

import exception.HotelException;
import java.util.HashMap;
import java.util.Map;
import java.util.Locale;

public class RoomFactoryRegistry {
		private final Map<String, RoomFactory> factories = new HashMap<>();

	public void register(String Type, RoomFactory factory) {
		factories.put(Type.toUpperCase(Locale.ROOT), factory);
	}

	public RoomFactory get(String type) {
		RoomFactory factory = factories.get(type.trim().toUpperCase(Locale.ROOT));
		if (factory == null) {
			throw new HotelException("Unknown room type: " + type);
		}
		return factory;
	}
}
