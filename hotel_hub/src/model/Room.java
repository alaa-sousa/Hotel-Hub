package model;

import java.util.Objects;

public abstract class Room {
	private final int number;
	private final RoomType type;
	private RoomStatus status;
	
	protected Room(int number, RoomType type, RoomStatus status) {
		this.number = number;
		this.type = Objects.requireNonNull(type, "type");
		this.status = Objects.requireNonNull(status, "status");
	}
	
	public abstract Money baseCharge(int nights);
	
	public int getNumber() {
		return number;
	}
	
	public RoomType getType() {
		return type;
	}
	
	public RoomStatus getStatus() {
		return status;
	}
	
	public boolean isBookable() {
		return status != RoomStatus.MAINTENANCE;
	}
	
	public boolean isReadyForCheckedIn() {
		return status == RoomStatus.AVAILABLE;
	}
	
	public void markOccupied() {
		status = RoomStatus.OCCUPIED;
	}
	
	public void markDirty() {
		status = RoomStatus.DIRTY;
	}
	
	public void markAvailable() {
		status = RoomStatus.AVAILABLE;
	}
}
