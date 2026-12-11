package notification;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Keeps a record of everything that happened in the system.
 * Used by AuditLogNotifier (booking events) and by CommandHistory (execute / undo / redo).
 * The Clock is injected so the time can be fixed in tests and acceptance scenarios.
 */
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

    /** Read-only view: nobody outside can add or delete entries. */
    public List<String> getEntries() {
        return Collections.unmodifiableList(entries);
    }

    public int size() {
        return entries.size();
    }
}
