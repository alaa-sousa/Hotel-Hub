package model;

public class SingleRoom extends Room {

    private static final Money RATE_PER_NIGHT = Money.of("50");

    public SingleRoom(int number, RoomStatus status) {
        super(number, status);
    }

    @Override
    public Money charges(int nights) {
        return RATE_PER_NIGHT.times(nights);
    }

    @Override
    public String typeName() {
        return "Single";
    }
}
