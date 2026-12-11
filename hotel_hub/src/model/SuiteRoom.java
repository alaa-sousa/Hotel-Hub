package model;

import java.math.BigDecimal;

public class SuiteRoom extends Room {
	private static final Money RATE = Money.of(new BigDecimal("150"));
	private static final Money BUTLER = Money.of(new BigDecimal("30"));
	private static final Money WELCOME_BAKET = Money.of(new BigDecimal("25"));
	
	public SuiteRoom(int number, RoomStatus status) {
		super(number, RoomType.SUITE, status);
	}
	
	@Override
	public Money baseCharge(int nights) {
		return RATE.add(BUTLER).multiply(BigDecimal.valueOf(nights)).add(WELCOME_BAKET);
	}
}
