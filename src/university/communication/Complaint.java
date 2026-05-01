package university.communication;

import java.io.*;
import java.util.*;

/**
 * 
 */
public class Complaint extends Request {

    /**
     * Default constructor
     */
    public Complaint() {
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
     * @return
     */
    public boolean submit() {
        return title != null && !title.trim().isEmpty()
                && content != null && !content.trim().isEmpty()
                && priority != null;
    }

}
