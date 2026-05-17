package university.users;

import university.academic.Course;
import university.academic.DayOfWeek;
import university.academic.Enrollment;
import university.academic.Lesson;
import university.academic.LessonType;
import university.academic.Major;
import university.academic.Room;
import university.communication.News;
import university.communication.Request;
import university.communication.RequestStatus;
import university.data.DataManager;
import university.exceptions.InvalidInputException;
import university.reports.MarksReport;
import university.research.ResearcherRole;
import university.validation.InputValidator;

import java.time.LocalTime;
import java.util.Comparator;
import java.util.Scanner;

public class Manager extends Employee {
    private static final long serialVersionUID = 1L;

    private ManagerType managerType;

    public Manager(String id, String username, String password, 
    		String email, String position, university.academic.Department department, ManagerType managerType) {
        super(id, username, password, email, position, department);
        this.managerType = managerType;
    }

    public ManagerType getManagerType() {
        return managerType;
    }

    public boolean assignCourseToTeacher(Course course, Teacher teacher) {
        if (course == null || teacher == null) {
            return false;
        }
        course.addInstructor(teacher);
        teacher.assignCourse(course);
        return true;
    }

    public boolean approveEnrollment(Enrollment e) {
        if (e == null || e.getCourse().hasStudent(e.getStudent())) {
            return false;
        }
        if (!e.getCourse().isAvailableFor(e.getStudent())) {
            return false;
        }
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
            System.out.println("7. Manage News");
            System.out.println("8. View Students/Teachers");
            System.out.println("9. View Requests");
            System.out.println("10. Inbox");
            System.out.println("11. View Rooms");
            System.out.println("12. Exit");
            String choice;
            try {
                choice = InputValidator.readMenuChoice(scanner, 1, 12);
            } catch (InvalidInputException e) {
                System.out.println("Invalid input: " + e.getMessage());
                continue;
            }
            if (choice.equals("12")) break;

            try {
                if (choice.equals("1")) {
                    boolean foundPending = false;
                    for (Course c : DataManager.getInstance().getCourses()) {
                        if (!c.getPendingEnrollments().isEmpty()) {
                            foundPending = true;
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
                    if (!foundPending) {
                        System.out.println("No pending registrations.");
                    }
                } else if (choice.equals("2")) {
                    String cCode = InputValidator.readIdentifier(scanner, "Enter Course Code: ", "Course code");
                    Course c = DataManager.getInstance().getCourseByCode(cCode);
                    if (c != null) {
                        String tId = InputValidator.readIdentifier(scanner, "Enter Teacher ID: ", "Teacher ID");
                        User u = DataManager.getInstance().getUserById(tId);
                        Teacher teacher = asTeacher(u);
                        if (teacher != null) {
                            assignCourseToTeacher(c, teacher);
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
                    int minYear = InputValidator.readIntInRange(scanner, "Minimum student year (1-4): ",
                            "Minimum year", 1, 4);
                    Course course = new Course(code, name, credits, (Major) null, minYear);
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
                    Teacher teacher = asTeacher(user);
                    if (course == null || teacher == null) {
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
                    Lesson lesson = DataManager.getInstance().generateLesson(course, teacher, type,
                            day, LocalTime.of(startHour, 0), LocalTime.of(startHour + 1, 50), expectedStudents);
                    if (lesson == null) {
                        System.out.println("No suitable room or teacher has a conflict.");
                    } else {
                        System.out.println("Generated: " + lesson);
                    }
                } else if (choice.equals("7")) {
                    manageNews(scanner);
                } else if (choice.equals("8")) {
                    System.out.println("1. Students by GPA");
                    System.out.println("2. Students alphabetically");
                    System.out.println("3. Teachers alphabetically");
                    String view = InputValidator.readMenuChoice(scanner, 1, 3);
                    if (view.equals("1")) {
                        DataManager.getInstance().getUsers().stream()
                                .map(this::asStudent)
                                .filter(student -> student != null)
                                .sorted(Comparator.comparingDouble((Student s) -> s.getTranscript().calculateGPA()).reversed())
                                .forEach(student -> System.out.println(formatStudentInfo(student)
                                        + ", GPA " + student.getTranscript().calculateGPA()));
                    } else if (view.equals("2")) {
                        DataManager.getInstance().getUsers().stream()
                                .map(this::asStudent)
                                .filter(student -> student != null)
                                .sorted(Comparator.comparing(Student::getName))
                                .forEach(student -> System.out.println(formatStudentInfo(student)));
                    } else {
                        DataManager.getInstance().getUsers().stream()
                                .map(this::asTeacher)
                                .filter(teacher -> teacher != null)
                                .sorted(Comparator.comparing(Teacher::getName))
                                .forEach(teacher -> System.out.println(teacher.getId() + " - " + teacher.getName()
                                        + " (" + teacher.getTitle() + ")"));
                    }
                } else if (choice.equals("9")) {
                    if (DataManager.getInstance().getRequests().isEmpty()) {
                        System.out.println("No requests.");
                        continue;
                    }
                    System.out.println("--- Requests ---");
                    DataManager.getInstance().getRequests().forEach(request -> {
                        System.out.println(request.toReadableString());
                        System.out.println();
                    });
                    if (!canSignRequests()) {
                        System.out.println("Only the Dean can approve, reject, and sign employee requests.");
                        continue;
                    }
                    String requestId = InputValidator.readIdentifier(scanner,
                            "Enter request ID to process: ", "Request ID");
                    Request request = DataManager.getInstance().getRequests().stream()
                            .filter(r -> r.getRequestId().equals(requestId)
                                    || r.getShortId().equalsIgnoreCase(requestId))
                            .findFirst()
                            .orElse(null);
                    if (request == null || request.getStatus() != RequestStatus.PENDING) {
                        System.out.println("Pending request not found.");
                        continue;
                    }
                    String decision = InputValidator.readOneOf(scanner, "Approve? (y/n): ",
                            "Decision", "y", "n");
                    if (decision.equals("y")) {
                        request.approve();
                    } else {
                        request.reject();
                    }
                    request.sign(this);
                    System.out.println("Request updated: " + request.getStatus());
                } else if (choice.equals("10")) {
                    DataManager.getInstance().getMessages().stream()
                            .filter(message -> getId().equals(message.getReceiver().getId()))
                            .forEach(message -> {
                                System.out.println(message);
                                message.markAsRead();
                            });
                } else if (choice.equals("11")) {
                    viewRooms(scanner);
                }
            } catch (InvalidInputException e) {
                System.out.println("Invalid input: " + e.getMessage());
            }
        }
    }

    private Teacher asTeacher(User user) {
        if (user instanceof Teacher) {
            return (Teacher) user;
        }
        if (user instanceof ResearcherRole && ((ResearcherRole) user).getBaseUser() instanceof Teacher) {
            return (Teacher) ((ResearcherRole) user).getBaseUser();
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

    private boolean canSignRequests() {
        return managerType == ManagerType.DEAN;
    }

    private String formatStudentInfo(Student student) {
        String supervisor = student.getYear() >= 4
                ? ", supervisor: " + (student.getSupervisor() == null
                        ? "not assigned"
                        : student.getSupervisor().getResearcherName())
                : "";
        return student.getId() + " - " + student.getName()
                + ", year " + student.getYear()
                + supervisor;
    }

    private void manageNews(Scanner scanner) throws InvalidInputException {
        while (true) {
            System.out.println("1. List News");
            System.out.println("2. Publish News");
            System.out.println("3. Edit News");
            System.out.println("4. Delete News");
            System.out.println("5. Back");
            String newsChoice = InputValidator.readMenuChoice(scanner, 1, 5);

            if (newsChoice.equals("1")) {
                if (DataManager.getInstance().getNewsList().isEmpty()) {
                    System.out.println("No news yet.");
                } else {
                    DataManager.getInstance().getNewsList().forEach(System.out::println);
                }
            } else if (newsChoice.equals("2")) {
                String title = InputValidator.readRequired(scanner, "News title: ", "Title");
                String content = InputValidator.readRequired(scanner, "News content: ", "Content");
                News news = new News(title, content, this);
                news.publish();
                DataManager.getInstance().addNews(news);
                System.out.println("News published with ID: " + news.getShortId());
            } else if (newsChoice.equals("3")) {
                editNews(scanner);
            } else if (newsChoice.equals("4")) {
                String newsId = InputValidator.readIdentifier(scanner, "News ID: ", "News ID");
                if (DataManager.getInstance().removeNews(newsId)) {
                    System.out.println("News deleted.");
                } else {
                    System.out.println("News not found.");
                }
            } else if (newsChoice.equals("5")) {
                return;
            }
        }
    }

    private void editNews(Scanner scanner) throws InvalidInputException {
        if (DataManager.getInstance().getNewsList().isEmpty()) {
            System.out.println("No news yet.");
            return;
        }
        DataManager.getInstance().getNewsList().forEach(System.out::println);

        String newsId = InputValidator.readIdentifier(scanner, "News ID: ", "News ID");
        News news = DataManager.getInstance().getNewsById(newsId);
        if (news == null) {
            System.out.println("News not found.");
            return;
        }

        while (true) {
            System.out.println("1. Edit Title");
            System.out.println("2. Edit Content");
            System.out.println("3. Back");
            String editChoice = InputValidator.readMenuChoice(scanner, 1, 3);

            if (editChoice.equals("1")) {
                String title = InputValidator.readRequired(scanner, "New title: ", "Title");
                System.out.println(news.editTitle(title) ? "Title updated." : "Could not update title.");
            } else if (editChoice.equals("2")) {
                String content = InputValidator.readRequired(scanner, "New content: ", "Content");
                System.out.println(news.editContent(content) ? "Content updated." : "Could not update content.");
            } else if (editChoice.equals("3")) {
                return;
            }
        }
    }

    private void viewRooms(Scanner scanner) throws InvalidInputException {
        while (true) {
            System.out.println("1. List Rooms With Schedule");
            System.out.println("2. Check Room Availability By Time");
            System.out.println("3. Back");
            String choice = InputValidator.readMenuChoice(scanner, 1, 3);

            if (choice.equals("1")) {
                for (Room room : DataManager.getInstance().getRooms()) {
                    System.out.println(room);
                    boolean hasLessons = false;
                    for (Course course : DataManager.getInstance().getCourses()) {
                        for (Lesson lesson : course.getLessons()) {
                            if (room.equals(lesson.getRoom())) {
                                hasLessons = true;
                                System.out.println("  Occupied: " + lesson.getDayOfWeek()
                                        + " " + lesson.getStartTime() + "-" + lesson.getEndTime()
                                        + " | " + course.getCourseCode()
                                        + " | " + lesson.getType());
                            }
                        }
                    }
                    if (!hasLessons) {
                        System.out.println("  Free: no scheduled lessons.");
                    }
                }
            } else if (choice.equals("2")) {
                university.academic.DayOfWeek day = InputValidator.readEnum(scanner,
                        "Day (MONDAY..SUNDAY): ", university.academic.DayOfWeek.class, "Day");
                int startHour = InputValidator.readIntInRange(scanner, "Start hour (8-19): ",
                        "Start hour", 8, 19);
                LocalTime start = LocalTime.of(startHour, 0);
                LocalTime end = LocalTime.of(startHour + 1, 50);
                for (Room room : DataManager.getInstance().getRooms()) {
                    Lesson busyLesson = findBusyLesson(room, day, start, end);
                    if (busyLesson == null) {
                        System.out.println(room + " -> FREE");
                    } else {
                        System.out.println(room + " -> OCCUPIED by "
                                + busyLesson.getCourse().getCourseCode()
                                + " " + busyLesson.getStartTime() + "-" + busyLesson.getEndTime());
                    }
                }
            } else if (choice.equals("3")) {
                return;
            }
        }
    }

    private Lesson findBusyLesson(Room room, university.academic.DayOfWeek day,
                                  LocalTime start, LocalTime end) {
        for (Course course : DataManager.getInstance().getCourses()) {
            for (Lesson lesson : course.getLessons()) {
                boolean sameRoom = room.equals(lesson.getRoom());
                boolean sameTime = lesson.getDayOfWeek() == day
                        && start.isBefore(lesson.getEndTime())
                        && end.isAfter(lesson.getStartTime());
                if (sameRoom && sameTime) {
                    return lesson;
                }
            }
        }
        return null;
    }
}
