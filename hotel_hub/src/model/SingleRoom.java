package model;

import java.math.BigDecimal;

public class SingleRoom extends Room {
	private static final Money RATE = Money.of(new BigDecimal("50"));
	
	public SingleRoom(int number, RoomStatus status) {
		super(number, RoomType.SINGLE, status);
	}
	
	@Override
	public Money baseCharge(int nights) {
		return RATE.multiply(BigDecimal.valueOf(nights));
	}
	
}