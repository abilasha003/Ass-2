import java.io.Serializable;
import java.time.LocalDateTime;

public class SystemLogEntry implements Serializable {
    private final LocalDateTime timestamp;
    private final String staffId;
    private final String actionType;
    private final String description;

    public SystemLogEntry(LocalDateTime timestamp, String staffId, String actionType, String description) {
        this.timestamp = timestamp;
        this.staffId = staffId;
        this.actionType = actionType;
        this.description = description;
    }

    public String toString() {
        return timestamp + " " + actionType + " by " + staffId + " :: " + description;
    }
}
