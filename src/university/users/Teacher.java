package university.users;

import university.academic.Course;
import university.academic.Enrollment;
import university.academic.Mark;
import university.communication.Complaint;
import university.communication.ComplaintPriority;
import university.communication.Message;
import university.data.DataManager;
import university.exceptions.InvalidInputException;
import university.logging.ActionType;
import university.research.Researcher;
import university.research.ResearcherRole;
import university.validation.InputValidator;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Teacher extends Employee {
    private static final long serialVersionUID = 1L;

    private TeacherTitle title;
    private List<Course> courses;

    public Teacher(String id, String username, String password, 
    		String email, String position, university.academic.Department department, 
    		TeacherTitle title) {
        super(id, username, password, email, position, department);
        this.title = title;
        this.courses = new ArrayList<>();
    }

    public void assignCourse(Course c) {
        if (!courses.contains(c)) courses.add(c);
    }

    public TeacherTitle getTitle() { return title; }
    public List<Course> getCourses() { return courses; }

    @Override
    public void executeMenu(Scanner scanner) {
        while (true) {
            System.out.println("\n--- Teacher Menu ---");
            System.out.println("1. View My Courses");
            System.out.println("2. Put Marks");
            System.out.println("3. View Course Students");
            System.out.println("4. Send Message");
            System.out.println("5. Send Complaint");
            System.out.println("6. Inbox");
            if (isProfessor()) {
                System.out.println("7. View Research Students");
                System.out.println("8. Exit");
            } else {
                System.out.println("7. Exit");
            }
            String choice;
            try {
                choice = InputValidator.readMenuChoice(scanner, 1, isProfessor() ? 8 : 7);
            } catch (InvalidInputException e) {
                System.out.println("Invalid input: " + e.getMessage());
                continue;
            }
            if ((!isProfessor() && choice.equals("7")) || (isProfessor() && choice.equals("8"))) break;

            try {
                if (choice.equals("1")) {
                    for (Course c : courses) {
                        System.out.println(c.getCourseCode() + " - " + c.getCourseName());
                    }
                } else if (choice.equals("2")) {
                    String code = InputValidator.readIdentifier(scanner, "Enter Course Code: ", "Course code");
                    Course c = courses.stream().filter(crs -> crs.getCourseCode().equals(code)).findFirst().orElse(null);
                    if (c != null) {
                        String sId = InputValidator.readIdentifier(scanner, "Enter Student ID: ", "Student ID");
                        Student s = c.getRegisteredStudents().stream().filter(st -> st.getId().equals(sId)).findFirst().orElse(null);
                        if (s != null) {
                            double att1 = InputValidator.readDoubleInRange(scanner,
                                    "Enter Attestation 1 (0-30): ", "Attestation 1", 0, 30);
                            double att2 = InputValidator.readDoubleInRange(scanner,
                                    "Enter Attestation 2 (0-30): ", "Attestation 2", 0, 30);
                            double fe = InputValidator.readDoubleInRange(scanner,
                                    "Enter Final Exam (0-40): ", "Final exam", 0, 40);
                            
                            Enrollment targetEnrollment = null;
                            for (Enrollment e : s.getTranscript().getRecords()) {
                                if (e.getCourse().equals(c)) {
                                    targetEnrollment = e;
                                    break;
                                }
                            }
                            
                            if (targetEnrollment != null) {
                                Mark m = targetEnrollment.getMark();
                                boolean wasPassing = m == null || m.isPassed();
                                if (m == null) {
                                    m = new Mark(att1, att2, fe);
                                    targetEnrollment.setMark(m);
                                } else {
                                    m.setAttestation1(att1);
                                    m.setAttestation2(att2);
                                    m.setFinalExam(fe);
                                }
                                if (wasPassing && !m.isPassed()) {
                                    s.addFail();
                                }
                                System.out.println("Mark updated.");
                            } else {
                                System.out.println("Student has no active enrollment record for this course.");
                            }
                        } else {
                            System.out.println("Student not found in this course.");
                        }
                    } else {
                        System.out.println("You are not teaching this course.");
                    }
                } else if (choice.equals("3")) {
                    String code = InputValidator.readIdentifier(scanner, "Enter Course Code: ", "Course code");
                    Course c = courses.stream().filter(crs -> crs.getCourseCode().equals(code)).findFirst().orElse(null);
                    if (c == null) {
                        System.out.println("You are not teaching this course.");
                    } else if (c.getRegisteredStudents().isEmpty()) {
                        System.out.println("No approved students yet.");
                    } else {
                        c.getRegisteredStudents().forEach(student ->
                                System.out.println(student.getId() + " - " + student.getName()
                                        + ", year " + student.getYear()
                                        + ", GPA " + student.getTranscript().calculateGPA()));
                    }
                } else if (choice.equals("4")) {
                    String receiverId = InputValidator.readIdentifier(scanner, "Enter receiver ID: ", "Receiver ID");
                    User receiver = DataManager.getInstance().getUserById(receiverId);
                    if (!canReceiveTeacherMessage(receiver)) {
                        System.out.println("Receiver must be a student, teacher, or manager.");
                        continue;
                    }
                    String content = InputValidator.readRequired(scanner, "Message: ", "Message");
                    DataManager.getInstance().addMessage(new Message(this, receiver, content));
                    DataManager.getInstance().addLog(this, ActionType.SEND_MESSAGE,
                            "Message sent to " + receiver.getId());
                    System.out.println("Message sent.");
                } else if (choice.equals("5")) {
                    String title = InputValidator.readRequired(scanner, "Complaint title: ", "Title");
                    String content = InputValidator.readRequired(scanner, "Complaint text: ", "Complaint");
                    ComplaintPriority priority = InputValidator.readEnum(scanner,
                            "Priority (LOW/MEDIUM/HIGH): ", ComplaintPriority.class, "Priority");
                    Complaint complaint = new Complaint(this, title, content, priority);
                    if (complaint.submit()) {
                        DataManager.getInstance().addRequest(complaint);
                        DataManager.getInstance().addLog(this, ActionType.SEND_COMPLAINT, title);
                        System.out.println("Complaint submitted.");
                    } else {
                        System.out.println("Complaint is incomplete.");
                    }
                } else if (choice.equals("6")) {
                    DataManager.getInstance().getMessages().stream()
                            .filter(message -> getId().equals(message.getReceiver().getId()))
                            .forEach(message -> {
                                System.out.println(message);
                                message.markAsRead();
                            });
                } else if (choice.equals("7") && isProfessor()) {
                    viewResearchStudents();
                }
            } catch (InvalidInputException e) {
                System.out.println("Invalid input: " + e.getMessage());
            }
        }
    }

    private boolean canReceiveTeacherMessage(User receiver) {
        User actualReceiver = unwrapRole(receiver);
        return actualReceiver instanceof Student
                || actualReceiver instanceof Teacher
                || actualReceiver instanceof Manager;
    }

    private boolean isProfessor() {
        return title == TeacherTitle.PROFESSOR;
    }

    private void viewResearchStudents() {
        Researcher currentResearcher = getCurrentResearcherRole();
        if (currentResearcher == null) {
            System.out.println("Researcher profile not found for this professor.");
            return;
        }

        boolean found = false;
        System.out.println("--- Research Students ---");
        for (User user : DataManager.getInstance().getUsers()) {
            Student student = asStudent(user);
            if (student == null || student.getYear() < 4) continue;
            Researcher supervisor = student.getSupervisor();
            if (supervisor != null && supervisor.getResearcherName().equals(currentResearcher.getResearcherName())) {
                found = true;
                System.out.println(student.getId() + " - " + student.getName()
                        + ", year " + student.getYear()
                        + ", GPA " + student.getTranscript().calculateGPA());
                if (user instanceof Researcher) {
                    System.out.println("  Research papers:");
                    ((Researcher) user).getPapers().forEach(paper ->
                            System.out.println("  - " + paper.getTitle()
                                    + " (" + paper.getPublicationDate() + ", citations "
                                    + paper.getCitations() + ")"));
                } else {
                    System.out.println("  Research papers: none");
                }
            }
        }
        if (!found) {
            System.out.println("No fourth-year research students supervised by you.");
        }
    }

    private Researcher getCurrentResearcherRole() {
        User storedUser = DataManager.getInstance().getUserById(getId());
        if (storedUser instanceof Researcher) {
            return (Researcher) storedUser;
        }
        return null;
    }

    private Student asStudent(User user) {
        if (user instanceof Student) {
            return (Student) user;
        }
        if (user instanceof ResearcherRole && ((ResearcherRole) user).getBaseUser() instanceof Student) {
            return (Student) ((ResearcherRole) user).getBaseUser();
        }
        return null;
    }

    private User unwrapRole(User user) {
        if (user instanceof ResearcherRole) {
            return ((ResearcherRole) user).getBaseUser();
        }
        return user;
    }
}
