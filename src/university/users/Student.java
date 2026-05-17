package university.users;

import university.academic.Course;
import university.academic.Enrollment;
import university.academic.Major;
import university.academic.TeacherRating;
import university.academic.Transcript;
import university.communication.Message;
import university.data.DataManager;
import university.exceptions.InvalidInputException;
import university.logging.ActionType;
import university.exceptions.LowHIndexException;
import university.research.Researcher;
import university.research.ResearcherRole;
import university.validation.InputValidator;

import java.util.Scanner;

public class Student extends User {
    private static final long serialVersionUID = 1L;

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
        if (supervisor == null) {
            throw new LowHIndexException("Supervisor must be a researcher.");
        }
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
            System.out.println("4. View Course Teachers");
            System.out.println("5. Rate Teacher");
            System.out.println("6. Send Message");
            System.out.println("7. Inbox");
            System.out.println("8. Exit");
            String choice;
            try {
                choice = InputValidator.readMenuChoice(scanner, 1, 8);
            } catch (InvalidInputException e) {
                System.out.println("Invalid input: " + e.getMessage());
                continue;
            }

            if (choice.equals("8")) break;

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
                        if (!selected.isAvailableFor(this)) {
                            System.out.println("Error: this course is not available for your major/year.");
                        } else if (selected.hasStudent(this) || selected.hasPendingEnrollment(this)) {
                            System.out.println("Error: you already registered or requested this course.");
                        } else if (this.totalCredits + selected.getCredits() > 21) {
                            System.out.println("Error: exceeds maximum 21 credits limit.");
                        } else {
                            Enrollment e = new Enrollment(this, selected);
                            if (selected.addPendingEnrollment(e)) {
                                System.out.println("Requested registration. Pending manager approval.");
                            } else {
                                System.out.println("Could not create registration request.");
                            }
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
                        if (c.isAvailableFor(this)) {
                            System.out.println(c.getCourseCode() + " - " + c.getCourseName() + " (" + c.getCredits() + " credits)");
                        }
                    }
                } else if (choice.equals("4")) {
                    String code = InputValidator.readIdentifier(scanner,
                            "Enter Course Code: ", "Course code");
                    Course course = DataManager.getInstance().getCourseByCode(code);
                    if (course == null) {
                        System.out.println("Course not found.");
                    } else if (course.getInstructors().isEmpty()) {
                        System.out.println("No teachers assigned yet.");
                    } else {
                        course.getInstructors().forEach(teacher ->
                                System.out.println(teacher.getId() + " - " + teacher.getName()
                                        + " (" + teacher.getTitle() + ")"));
                    }
                } else if (choice.equals("5")) {
                    String code = InputValidator.readIdentifier(scanner,
                            "Enter Course Code: ", "Course code");
                    Course course = DataManager.getInstance().getCourseByCode(code);
                    if (course == null || !course.hasStudent(this)) {
                        System.out.println("You can rate teachers only for approved courses.");
                        continue;
                    }
                    String teacherId = InputValidator.readIdentifier(scanner,
                            "Enter Teacher ID: ", "Teacher ID");
                    Teacher teacher = course.getInstructors().stream()
                            .filter(t -> t.getId().equals(teacherId))
                            .findFirst()
                            .orElse(null);
                    if (teacher == null) {
                        System.out.println("Teacher is not assigned to this course.");
                        continue;
                    }
                    int score = InputValidator.readIntInRange(scanner, "Score (1-5): ",
                            "Rating", 1, 5);
                    String comment = InputValidator.readRequired(scanner, "Comment: ", "Comment");
                    if (DataManager.getInstance().addTeacherRating(new TeacherRating(this, teacher, score, comment))) {
                        System.out.println("Rating saved.");
                    } else {
                        System.out.println("Could not save rating.");
                    }
                } else if (choice.equals("6")) {
                    String receiverId = InputValidator.readIdentifier(scanner, "Enter teacher/manager ID: ",
                            "Receiver ID");
                    User receiver = DataManager.getInstance().getUserById(receiverId);
                    if (!canReceiveStudentMessage(receiver)) {
                        System.out.println("Receiver must be a teacher or manager.");
                        continue;
                    }
                    String content = InputValidator.readRequired(scanner, "Message: ", "Message");
                    DataManager.getInstance().addMessage(new Message(this, receiver, content));
                    DataManager.getInstance().addLog(this, ActionType.SEND_MESSAGE,
                            "Message sent to " + receiver.getId());
                    System.out.println("Message sent.");
                } else if (choice.equals("7")) {
                    DataManager.getInstance().getMessages().stream()
                            .filter(message -> getId().equals(message.getReceiver().getId()))
                            .forEach(message -> {
                                System.out.println(message);
                                message.markAsRead();
                            });
                }
            } catch (InvalidInputException e) {
                System.out.println("Invalid input: " + e.getMessage());
            }
        }
    }

    private boolean canReceiveStudentMessage(User receiver) {
        User actualReceiver = unwrapRole(receiver);
        return actualReceiver instanceof Teacher || actualReceiver instanceof Manager;
    }

    private User unwrapRole(User user) {
        if (user instanceof ResearcherRole) {
            return ((ResearcherRole) user).getBaseUser();
        }
        return user;
    }
}
