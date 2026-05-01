package university.communication;

import java.io.*;
import java.util.*;

import university.academic.Course;
import university.users.Manager;
import university.users.Student;

/**
 * 
 */
public class RegistrationRequest extends Request {

    /**
     * Default constructor
     */
    public RegistrationRequest() {
    }

    /**
     * 
     */
    private Student student;

    /**
     * 
     */
    private Course course;




    /**
     * @param manager 
     * @return
     */
    public boolean process(Manager manager) {
        if (manager == null || student == null || course == null) return false;
        boolean approved = manager.approveEnrollment(new university.academic.Enrollment(student, course));
        if (approved) {
            approve();
            sign(manager);
        } else {
            reject();
        }
        return approved;
    }

}
