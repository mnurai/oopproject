package university.logging;

import java.io.Serializable;
import java.time.LocalDateTime;

public class LogEntry implements Serializable {
    private static final long serialVersionUID = 1L;

    private LocalDateTime timestamp;
    private String userId;
    private ActionType action;
    private String details;

    public LogEntry() {
        this("system", ActionType.LOGIN, "");
    }

    public LogEntry(String userId, ActionType action, String details) {
        this.timestamp = LocalDateTime.now();
        this.userId = userId;
        this.action = action;
        this.details = details;
    }

    public LocalDateTime getTimestamp() { return timestamp; }
    public String getUserId() { return userId; }
    public ActionType getAction() { return action; }
    public String getDetails() { return details; }

    @Override
    public String toString() {
        return "[" + timestamp + "] " + userId + " " + action + " - " + details;
    }
}
