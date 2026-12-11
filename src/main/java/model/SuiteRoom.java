package model;

public class SuiteRoom extends Room {

    private static final Money RATE_PER_NIGHT = Money.of("150");
    private static final Money BUTLER_PER_NIGHT = Money.of("30");
    private static final Money WELCOME_BASKET = Money.of("25");

    public SuiteRoom(int number, RoomStatus status) {
        super(number, status);
    }

    @Override
    public Money charges(int nights) {
        return RATE_PER_NIGHT.add(BUTLER_PER_NIGHT).times(nights).add(WELCOME_BASKET);
    }

    @Override
    public String typeName() {
        return "Suite";
    }
}
