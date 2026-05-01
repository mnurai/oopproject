package university.core;


import java.io.*;
import java.util.*;

import university.academic.Course;
import university.academic.Department;
import university.academic.Major;
import university.academic.School;
import university.communication.Message;
import university.communication.News;
import university.logging.LogEntry;
import university.users.User;

/**
 * 
 */
public final class UniversitySystem {

    /**
     * Default constructor
     */
    private UniversitySystem() {
    	users = new ArrayList<>();
    	courses = new ArrayList<>();
    	schools = new ArrayList<>();
    	departments = new ArrayList<>();
    	majors = new ArrayList<>();
    	newsList = new ArrayList<>();
    	messages = new ArrayList<>();
    	logs = new ArrayList<>();
    }

    /**
     * 
     */
    private static UniversitySystem instance;

    /**
     * 
     */
    private List<User>  users;

    /**
     * 
     */
    private List<Course> courses;

    /**
     * 
     */
    private List<School> schools;

    /**
     * 
     */
    private List<Department> departments;

    /**
     * 
     */
    private List<Major> majors;

    /**
     * 
     */
    private List<News> newsList;

    /**
     * 
     */
    private List<Message>  messages;

    /**
     * 
     */
    private List<LogEntry> logs;















    /**
     * @return
     */
    public static UniversitySystem getInstance() {
        if (instance == null) {
        	instance = new UniversitySystem(); 
        }
        return instance;
    }

    /**
     * @param username 
     * @param password 
     * @return
     */
    public User authenticate(String username, String password) {
        for (User user : users) {
        	if (user.getUsername().equals(username)
        		&& user.getPassword().equals(password)){
        		return user; 
        	}
        }
        return null; 
    }

    /**
     * @param user 
     * @return
     */
    public boolean addUser(User user) {
        return users.add(user);
    }

    /**
     * @param user 
     * @return
     */
    public boolean removeUser(User user) {
    	return users.remove(user);
    }

    public List<User> getUsers() {
        return users;
    }

    public List<Course> getCourses() {
        return courses;
    }

}