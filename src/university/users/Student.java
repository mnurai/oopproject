package university.users;

import university.academic.Course;
import university.academic.Enrollment;
import university.academic.Major;
import university.academic.Transcript;
import university.data.DataManager;
import university.exceptions.InvalidInputException;
import university.research.LowHIndexException;
import university.research.Researcher;
import university.validation.InputValidator;

import java.util.Scanner;

public class Student extends User {
    private static final long serialVersionUID = 1L;

	private String admissionInfo;
    private Major major;
    private int year;
    private int totalCredits;
    private int fails;
    private Transcript transcript;
    private Researcher supervisor;

    public Student(String id, String username, String password, String email, Major major, int year) {
        super(id, username, password, email);
        this.major = major;
        this.year = year;
        this.totalCredits = 0;
        this.fails = 0;
        this.transcript = new Transcript(this);
    }

    public void setSupervisor(Researcher supervisor) throws LowHIndexException {
        if (year < 4) {
            this.supervisor = supervisor;
            return;
        }
        if (supervisor.calculateHIndex() < 3) {
            throw new LowHIndexException("Supervisor h-index is less than 3! Cannot assign.");
        }
        this.supervisor = supervisor;
    }

    public Major getMajor() { return major; }
    public int getYear() { return year; }
    public Researcher getSupervisor() { return supervisor; }
    public int getTotalCredits() { return totalCredits; }
    public void addCredits(int cr) { this.totalCredits += cr; }
    public Transcript getTranscript() { return transcript; }
    public int getFails() { return fails; }
    public void addFail() { this.fails++; }

    @Override
    public void executeMenu(Scanner scanner) {
        while (true) {
            System.out.println("\n--- Student Menu ---");
            System.out.println("1. Register for Course");
            System.out.println("2. View Transcript");
            System.out.println("3. View Available Courses");
            System.out.println("4. Exit");
            String choice;
            try {
                choice = InputValidator.readMenuChoice(scanner, 1, 4);
            } catch (InvalidInputException e) {
                System.out.println("Invalid input: " + e.getMessage());
                continue;
            }

            if (choice.equals("4")) break;

            try {
                if (choice.equals("1")) {
                    if (fails >= 3) {
                        System.out.println("Registration blocked: 3 or more fails.");
                        continue;
                    }
                    String code = InputValidator.readIdentifier(scanner,
                            "Enter Course Code to register: ", "Course code");
                    Course selected = DataManager.getInstance().getCourseByCode(code);
                    if (selected != null) {
                        if (this.totalCredits + selected.getCredits() > 21) {
                            System.out.println("Error: exceeds maximum 21 credits limit.");
                        } else {
                            Enrollment e = new Enrollment(this, selected);
                            selected.addPendingEnrollment(e);
                            System.out.println("Requested registration. Pending manager approval.");
                        }
                    } else {
                        System.out.println("Course not found.");
                    }
                } else if (choice.equals("2")) {
                    System.out.println("--- Transcript ---");
                    System.out.println("GPA: " + transcript.calculateGPA());
                    for (Enrollment e : transcript.getRecords()) {
                        if (e.getMark() != null) {
                            System.out.println(e.getCourse().getCourseName() + ": " + e.getMark().getTotal());
                        }
                    }
                } else if (choice.equals("3")) {
                    System.out.println("--- Courses ---");
                    for (Course c : DataManager.getInstance().getCourses()) {
                        System.out.println(c.getCourseCode() + " - " + c.getCourseName() + " (" + c.getCredits() + " credits)");
                    }
                }
            } catch (InvalidInputException e) {
                System.out.println("Invalid input: " + e.getMessage());
            }
        }
    }
}
