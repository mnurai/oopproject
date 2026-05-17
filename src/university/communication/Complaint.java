package university.communication;

import university.users.Employee;

/**
 * 
 */
public class Complaint extends Request {

    /**
     * Default constructor
     */
    public Complaint() {
    }

    public Complaint(Employee sender, String title, String content, ComplaintPriority priority) {
        super(sender);
        this.title = title;
        this.content = content;
        this.priority = priority;
    }

    /**
     * 
     */
    private String title;

    /**
     * 
     */
    private String content;

    /**
     * 
     */
    private ComplaintPriority priority;





    /**
     * 
     */
    public boolean submit() {
        return title != null && !title.trim().isEmpty()
                && content != null && !content.trim().isEmpty()
                && priority != null;
    }

    @Override
    public String getRequestType() {
        return "Complaint";
    }

    @Override
    public String getSummary() {
        return "Priority: " + priority + ", Title: " + title + ", Text: " + content;
    }

}
