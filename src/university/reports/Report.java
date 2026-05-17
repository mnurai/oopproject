package university.reports;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 
 */
public class Report {
    /**
     * Default constructor
     */
    public Report() {
        this.reportId = UUID.randomUUID().toString();
        this.createdAt = LocalDateTime.now();
        this.title = "Report";
        this.content = "";
    }

    /**
     * 
     */
    protected String reportId;

    /**
     * 
     */
    protected LocalDateTime createdAt;

    /**
     * 
     */
    protected String title;

    /**
     * 
     */
    protected String content;

    /**
     * @return
     */
    public String getTitle() {
        return title;
    }

    /**
     * @return
     */
    public LocalDate getCreatedDate() {
        return createdAt.toLocalDate();
    }

    public String getContent() {
        return content;
    }

    @Override
    public String toString() {
        return title + "\nCreated: " + createdAt + "\n" + content;
    }

}
