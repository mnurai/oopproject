package university.users;

import university.academic.Course;
import university.academic.DayOfWeek;
import university.academic.Enrollment;
import university.academic.Lesson;
import university.academic.LessonType;
import university.academic.Major;
import university.data.DataManager;
import university.exceptions.InvalidInputException;
import university.reports.MarksReport;
import university.validation.InputValidator;

import java.time.LocalTime;
import java.util.Scanner;

public class Manager extends Employee {
    private static final long serialVersionUID = 1L;

    private ManagerType managerType;

    public Manager(String id, String username, String password, 
    		String email, String position, university.academic.Department department, ManagerType managerType) {
        super(id, username, password, email, position, department);
        this.managerType = managerType;
    }

    public boolean assignCourseToTeacher(Course course, Teacher teacher) {
        course.addInstructor(teacher);
        teacher.assignCourse(course);
        return true;
    }

    public boolean approveEnrollment(Enrollment e) {
        if (e.getStudent().getTotalCredits() + e.getCourse().getCredits() > 21) {
            return false;
        }
        e.approve();
        e.getCourse().registerStudent(e.getStudent());
        e.getCourse().addApprovedEnrollment(e);
        e.getStudent().getTranscript().addRecord(e);
        e.getStudent().addCredits(e.getCourse().getCredits());
        return true;
    }

    public boolean rejectEnrollment(Enrollment e) {
        e.reject();
        return true;
    }

    @Override
    public void executeMenu(Scanner scanner) {
        while (true) {
            System.out.println("\n--- Manager Menu ---");
            System.out.println("1. Approve Registrations");
            System.out.println("2. Assign Teachers to Courses");
            System.out.println("3. Add Course");
            System.out.println("4. Marks Report");
            System.out.println("5. Research Papers");
            System.out.println("6. Generate Lesson Schedule");
            System.out.println("7. Exit");
            String choice;
            try {
                choice = InputValidator.readMenuChoice(scanner, 1, 7);
            } catch (InvalidInputException e) {
                System.out.println("Invalid input: " + e.getMessage());
                continue;
            }
            if (choice.equals("7")) break;

            try {
                if (choice.equals("1")) {
                    for (Course c : DataManager.getInstance().getCourses()) {
                        if (!c.getPendingEnrollments().isEmpty()) {
                            System.out.println("Course: " + c.getCourseCode());
                            for (Enrollment e : c.getPendingEnrollments()) {
                                System.out.println("Pending: " + e.getStudent().getName());
                                String approval = InputValidator.readOneOf(scanner, "Approve? (y/n): ",
                                        "Approval choice", "y", "n");
                                if (approval.equals("y")) {
                                    if (!approveEnrollment(e)) {
                                        System.out.println("Cannot approve: credit limit would be exceeded.");
                                        continue;
                                    }
                                    System.out.println("Approved " + e.getStudent().getName());
                                } else {
                                    rejectEnrollment(e);
                                }
                            }
                            c.clearPending();
                        }
                    }
                } else if (choice.equals("2")) {
                    String cCode = InputValidator.readIdentifier(scanner, "Enter Course Code: ", "Course code");
                    Course c = DataManager.getInstance().getCourseByCode(cCode);
                    if (c != null) {
                        String tId = InputValidator.readIdentifier(scanner, "Enter Teacher ID: ", "Teacher ID");
                        User u = DataManager.getInstance().getUserById(tId);
                        if (u instanceof Teacher) {
                            assignCourseToTeacher(c, (Teacher) u);
                            System.out.println("Assigned successfully.");
                        } else {
                            throw new InvalidInputException("User is not a Teacher.");
                        }
                    } else {
                        throw new InvalidInputException("Course not found.");
                    }
                } else if (choice.equals("3")) {
                    String code = InputValidator.readIdentifier(scanner, "Enter Course Code: ", "Course code");
                    String name = InputValidator.readRequired(scanner, "Enter Course Name: ", "Course name");
                    int credits = InputValidator.readIntInRange(scanner, "Enter Credits: ", "Credits", 1, 30);
                    Course course = new Course(code, name, credits, (Major) null, 1);
                    if (DataManager.getInstance().addCourse(course)) {
                        System.out.println("Course added.");
                    } else {
                        System.out.println("Course already exists.");
                    }
                } else if (choice.equals("4")) {
                    String code = InputValidator.readIdentifier(scanner, "Enter Course Code: ", "Course code");
                    Course course = DataManager.getInstance().getCourseByCode(code);
                    if (course == null) {
                        throw new InvalidInputException("Course not found.");
                    } else {
                        System.out.println(new MarksReport().generateFor(course));
                    }
                } else if (choice.equals("5")) {
                    DataManager.getInstance().printResearchMenuHelp();
                    String sort = InputValidator.readMenuChoice(scanner, 1, 3);
                    DataManager.getInstance().printAllResearchPapers(
                            DataManager.getInstance().paperComparatorByChoice(sort));
                } else if (choice.equals("6")) {
                    String code = InputValidator.readIdentifier(scanner, "Enter Course Code: ", "Course code");
                    Course course = DataManager.getInstance().getCourseByCode(code);
                    String teacherId = InputValidator.readIdentifier(scanner, "Enter Teacher ID: ", "Teacher ID");
                    User user = DataManager.getInstance().getUserById(teacherId);
                    if (course == null || !(user instanceof Teacher)) {
                        throw new InvalidInputException("Course or teacher not found.");
                    }
                    LessonType type = InputValidator.readEnum(scanner, "Lesson type (LECTURE/PRACTICE): ",
                            LessonType.class, "Lesson type");
                    DayOfWeek day = InputValidator.readEnum(scanner, "Day (MONDAY..SUNDAY): ",
                            DayOfWeek.class, "Day");
                    int startHour = InputValidator.readIntInRange(scanner, "Start hour (8-19): ",
                            "Start hour", 8, 19);
                    int expectedStudents = InputValidator.readIntInRange(scanner, "Expected students: ",
                            "Expected students", 1, 500);
                    Lesson lesson = DataManager.getInstance().generateLesson(course, (Teacher) user, type,
                            day, LocalTime.of(startHour, 0), LocalTime.of(startHour + 1, 50), expectedStudents);
                    if (lesson == null) {
                        System.out.println("No suitable room or teacher has a conflict.");
                    } else {
                        System.out.println("Generated: " + lesson);
                    }
                }
            } catch (InvalidInputException e) {
                System.out.println("Invalid input: " + e.getMessage());
            }
        }
    }
}
