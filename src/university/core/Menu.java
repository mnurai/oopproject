package university.core;

import java.io.*;
import java.util.*;

import university.users.Manager;
import university.users.Student;
import university.users.Teacher;
import university.users.User;

/**
 * 
 */
public class Menu {

    /**
     * Default constructor
     */
    public Menu() {
    }

    /**
     * @return
     */
    public String showLoginMenu() {
        return "1. Login\n2. Exit";
    }

    /**
     * @param user  
     * @return
     */
    public String showUserMenu(User user ) {
        if (user instanceof Student) return showStudentMenu((Student) user);
        if (user instanceof Teacher) return showTeacherMenu((Teacher) user);
        if (user instanceof Manager) return showManagerMenu((Manager) user);
        return "1. View profile\n2. Exit";
    }

    /**
     * @param student  
     * @return
     */
    public String showStudentMenu(Student student ) {
        return "1. Register for Course\n2. View Transcript\n3. View Available Courses\n4. Exit";
    }

    /**
     * @param teacher  
     * @return
     */
    public String showTeacherMenu(Teacher teacher ) {
        return "1. View My Courses\n2. Put Marks\n3. Exit";
    }

    /**
     * @param manager  
     * @return
     */
    public String showManagerMenu(Manager manager ) {
        return "1. Approve Registrations\n2. Assign Teachers to Courses\n3. Exit";
    }

}
