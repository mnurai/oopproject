package university.reports;

import java.io.*;
import java.time.LocalDateTime;
import java.util.*;

import university.academic.Course;
import university.users.Teacher;

/**
 * 
 */
public class GradeReport extends Report {
    private static final long serialVersionUID = 1L;

    /**
     * Default constructor
     */
    public GradeReport() {
        super();
        this.title = "Grade Report";
    }

    /**
     * 
     */
    private Course course;

    /**
     * 
     */
    private Teacher teacher;

    /**
     * 
     */
    private String semester;

    /**
     * 
     */
    private LocalDateTime generatedAt;




    /**
     * @return
     */
    public boolean generate() {
        if (course == null) return false;
        MarksReport marksReport = new MarksReport();
        content = marksReport.generateFor(course);
        generatedAt = LocalDateTime.now();
        return true;
    }

}
