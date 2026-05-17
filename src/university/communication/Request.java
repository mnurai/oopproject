package university.communication;

import university.users.Employee;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

public abstract class Request implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter DISPLAY_DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private String requestId;
    private LocalDateTime createdAt;
    private RequestStatus status;
    private Employee sender;
    private String signedBy;

    public Request() {
        this(null);
    }

    public Request(Employee sender) {
        this.requestId = UUID.randomUUID().toString();
        this.createdAt = LocalDateTime.now();
        this.status = RequestStatus.PENDING;
        this.sender = sender;
    }

    public RequestStatus getStatus() { return status; }
    public Employee getSender() { return sender; }
    public String getSignedBy() { return signedBy; }
    public String getRequestId() { return requestId; }
    public String getShortId() { return requestId.substring(0, 8); }
    public String getCreatedAtText() { return createdAt.format(DISPLAY_DATE_FORMAT); }

    public String getRequestType() {
        return getClass().getSimpleName();
    }

    public String getSummary() {
        return "No details";
    }

    public String toReadableString() {
        return "[" + getShortId() + "] " + getRequestType() + "\n" +
                "  From: " + (sender == null ? "unknown" : sender.getName()) + "\n" +
                "  Status: " + status + "\n" +
                "  Created: " + getCreatedAtText() + "\n" +
                "  Signed by: " + (signedBy == null ? "-" : signedBy) + "\n" +
                "  Details: " + getSummary();
    }

    public boolean approve() {
        status = RequestStatus.APPROVED;
        return true;
    }

    public boolean reject() {
        status = RequestStatus.REJECTED;
        return true;
    }

    public void sign(Employee signer) {
        signedBy = signer == null ? null : signer.getName();
    }

    @Override
    public String toString() {
        return toReadableString();
    }
}
