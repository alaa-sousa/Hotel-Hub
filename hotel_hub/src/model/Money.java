package model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public final class Money implements Comparable<Money> {
	private final BigDecimal amount;

	public Money(BigDecimal amount) {
		this.amount = Objects.requireNonNull(amount, "amount");
	}
	
	public static Money of (BigDecimal amount) {
		return new Money(amount);
	}
	
	public static Money zero() {
		return new Money(BigDecimal.ZERO);
	}
	
	public Money add(Money other) {
		return new Money(amount.add(other.amount));
	}
	
	public Money subtract(Money other) {
		return new Money(amount.subtract(other.amount));
	}
	
	public Money multiply(BigDecimal factor) {
		return new Money(amount.multiply(factor));
	}
	
	public Money rounded() {
		return new Money(amount.setScale(2, RoundingMode.HALF_UP));
	}
	
	public BigDecimal getAmount() {
		return amount;
	}

	@Override
	public int compareTo(Money other) {
		return this.amount.compareTo(other.amount);
	}

	@Override
	public boolean equals(Object o) {
		return o instanceof Money m && amount.compareTo(m.amount) == 0;
	}

	@Override
	public int hashCode() {
		return amount.stripTrailingZeros().hashCode();
	}
	
	@Override
	public String toString() {
		return rounded().amount.toPlainString();
	}

}
