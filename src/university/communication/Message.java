package university.communication;

import university.users.Employee;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.UUID;

public class Message implements Serializable {
    private static final long serialVersionUID = 1L;

    private String messageId;
    protected Employee sender;
    protected Employee receiver;
    protected String content;
    protected LocalDateTime sentAt;
    private boolean isRead;

    public Message() {
        this(null, null, "");
    }

    public Message(Employee sender, Employee receiver, String content) {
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

    @Override
    public String toString() {
        return "Message from " + (sender == null ? "unknown" : sender.getName()) +
                " to " + (receiver == null ? "unknown" : receiver.getName()) +
                ": " + content + (isRead ? " [read]" : " [unread]");
    }
}
