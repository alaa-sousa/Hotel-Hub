package model;

import java.math.BigDecimal;

public class DoubleRoom extends Room {
	private static final Money RATE = Money.of(new BigDecimal("80"));
	private static final Money BREAKFAST = Money.of(new BigDecimal("10"));
	
	public DoubleRoom(int number, RoomStatus status) {
		super(number, RoomType.DOUBLE, status);
	}
	
	@Override
	public Money baseCharge(int nights) {
		return RATE.add(BREAKFAST).multiply(BigDecimal.valueOf(nights));
	}
}
