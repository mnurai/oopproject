package university.communication;

import university.users.User;
import university.research.ResearcherRole;
import university.users.Employee;
import university.users.Manager;
import university.users.Student;
import university.users.Teacher;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.UUID;

public class Message implements Serializable {
    private static final long serialVersionUID = 1L;

    private String messageId;
    protected User sender;
    protected User receiver;
    protected String content;
    protected LocalDateTime sentAt;
    private boolean isRead;

    public Message() {
        this(null, null, "");
    }

    public Message(User sender, User receiver, String content) {
        this.messageId = UUID.randomUUID().toString();
        this.sender = sender;
        this.receiver = receiver;
        this.content = content;
        this.sentAt = LocalDateTime.now();
        this.isRead = false;
    }

    public boolean markAsRead() {
        isRead = true;
        return true;
    }

    public User getSender() { return sender; }
    public User getReceiver() { return receiver; }
    public String getContent() { return content; }
    public boolean isRead() { return isRead; }

    @Override
    public String toString() {
        return "From: " + formatUser(sender) +
                "\nTo: " + formatUser(receiver) +
                "\nMessage: " + content +
                "\nStatus: " + (isRead ? "read" : "unread");
    }

    private String formatUser(User user) {
        if (user == null) return "unknown";
        if (!shouldShowOccupation(user)) {
            return user.getName();
        }
        return user.getName() + " (" + getOccupation(user) + ")";
    }

    private boolean shouldShowOccupation(User user) {
        if (user instanceof ResearcherRole) {
            return shouldShowOccupation(((ResearcherRole) user).getBaseUser());
        }
        return !(user instanceof Manager);
    }

    private String getOccupation(User user) {
        if (user instanceof ResearcherRole) {
            User baseUser = ((ResearcherRole) user).getBaseUser();
            return getOccupation(baseUser) + ", Researcher";
        }
        if (user instanceof Teacher) {
            return formatOccupation(((Teacher) user).getTitle().toString());
        }
        if (user instanceof Manager) {
            return formatOccupation(((Manager) user).getManagerType().toString());
        }
        if (user instanceof Student) {
            return "Student";
        }
        if (user instanceof Employee) {
            return ((Employee) user).getPosition();
        }
        return user.getClass().getSimpleName();
    }

    private String formatOccupation(String value) {
        String[] words = value.toLowerCase().split("_");
        StringBuilder result = new StringBuilder();
        for (String word : words) {
            if (word.isEmpty()) continue;
            if (result.length() > 0) result.append(' ');
            result.append(Character.toUpperCase(word.charAt(0)));
            if (word.length() > 1) {
                result.append(word.substring(1));
            }
        }
        return result.toString();
    }
}
