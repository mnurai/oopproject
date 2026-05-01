package university.communication;

import university.users.Employee;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.UUID;

public abstract class Request implements Serializable {
    private static final long serialVersionUID = 1L;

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
        return requestId + " " + status + " created " + createdAt;
    }
}
