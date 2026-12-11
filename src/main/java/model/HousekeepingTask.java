package model;

import java.util.Objects;

public class HousekeepingTask {

    private final String id;
    private final Room room;
    private final String bookingId;
    private boolean completed;

    public HousekeepingTask(String id, Room room, String bookingId) {
        this.id = Objects.requireNonNull(id, "id");
        this.room = Objects.requireNonNull(room, "room");
        this.bookingId = Objects.requireNonNull(bookingId, "bookingId");
    }

    public void complete() {
        completed = true;
    }

    public String getId() {
        return id;
    }

    public Room getRoom() {
        return room;
    }

    public String getBookingId() {
        return bookingId;
    }

    public boolean isCompleted() {
        return completed;
    }
}
