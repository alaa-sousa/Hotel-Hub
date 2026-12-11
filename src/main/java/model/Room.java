package model;

import java.util.Objects;

public abstract class Room {

    private final int number;
    private RoomStatus status;

    protected Room(int number, RoomStatus status) {
        this.number = number;
        this.status = Objects.requireNonNull(status, "status");
    }

    public abstract Money charges(int nights);

    public abstract String typeName();

    public int getNumber() {
        return number;
    }

    public RoomStatus getStatus() {
        return status;
    }

    public boolean isBookable() {
        return status != RoomStatus.MAINTENANCE;
    }

    public boolean isReadyForCheckIn() {
        return status == RoomStatus.AVAILABLE;
    }

    public void markOccupied() {
        status = RoomStatus.OCCUPIED;
    }

    public void markDirty() {
        status = RoomStatus.DIRTY;
    }

    public void markCleaned() {
        status = RoomStatus.AVAILABLE;
    }

    public void restoreStatus(RoomStatus previous) {
        status = Objects.requireNonNull(previous, "previous");
    }

    @Override
    public String toString() {
        return "Room " + number + " (" + typeName() + ", " + status + ")";
    }
}
