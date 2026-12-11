package notification;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AuditLog {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final Clock clock;
    private final List<String> entries = new ArrayList<>();

    public AuditLog(Clock clock) {
        this.clock = clock;
    }

    public void record(String message) {
        String time = LocalDateTime.now(clock).format(FORMAT);
        entries.add("[" + time + "] " + message);
    }

    public List<String> getEntries() {
        return Collections.unmodifiableList(entries);
    }

    public int size() {
        return entries.size();
    }
}
