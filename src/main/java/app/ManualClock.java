package app;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;

public class ManualClock extends Clock {

    private final ZoneId zone;
    private Instant instant;

    public ManualClock(LocalDate today, ZoneId zone) {
        this.zone = zone;
        setDate(today);
    }

    public void setDate(LocalDate date) {
        this.instant = date.atTime(LocalTime.NOON).atZone(zone).toInstant();
    }

    public LocalDate today() {
        return LocalDate.now(this);
    }

    @Override
    public ZoneId getZone() {
        return zone;
    }

    @Override
    public Clock withZone(ZoneId newZone) {
        return new ManualClock(today(), newZone);
    }

    @Override
    public Instant instant() {
        return instant;
    }
}
