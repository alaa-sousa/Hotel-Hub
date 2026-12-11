package model;

public class DoubleRoom extends Room {

    private static final Money RATE_PER_NIGHT = Money.of("80");
    private static final Money BREAKFAST_PER_NIGHT = Money.of("10");

    public DoubleRoom(int number, RoomStatus status) {
        super(number, status);
    }

    @Override
    public Money charges(int nights) {
        return RATE_PER_NIGHT.add(BREAKFAST_PER_NIGHT).times(nights);
    }

    @Override
    public String typeName() {
        return "Double";
    }
}
