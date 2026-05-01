package university.logging;

import university.users.User;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class LogManager implements Serializable {
    private static final long serialVersionUID = 1L;

    private List<LogEntry> logs;

    public LogManager() {
        logs = new ArrayList<>();
    }

    public void log(User user, ActionType action, String details) {
        logs.add(new LogEntry(user == null ? "system" : user.getId(), action, details));
    }

    public List<LogEntry> getAllLogs() {
        return logs;
    }

    public List<LogEntry> getLogsByUser(User user) {
        if (user == null) return new ArrayList<>();
        return logs.stream()
                .filter(log -> user.getId().equals(log.getUserId()))
                .collect(Collectors.toList());
    }

    public List<LogEntry> getLogsByAction(ActionType action) {
        return logs.stream()
                .filter(log -> log.getAction() == action)
                .collect(Collectors.toList());
    }

    public List<LogEntry> getLogsBetween(LocalDateTime start, LocalDateTime end) {
        return logs.stream()
                .filter(log -> !log.getTimestamp().isBefore(start) && !log.getTimestamp().isAfter(end))
                .collect(Collectors.toList());
    }
}
