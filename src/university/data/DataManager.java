package university.data;

import university.academic.Course;
import university.academic.Department;
import university.academic.Enrollment;
import university.academic.Major;
import university.academic.Mark;
import university.academic.DayOfWeek;
import university.academic.Lesson;
import university.academic.LessonType;
import university.academic.Room;
import university.academic.RoomType;
import university.academic.ScheduleGenerator;
import university.academic.School;
import university.logging.ActionType;
import university.logging.LogEntry;
import university.research.PaperCitationsComparator;
import university.research.PaperDateComparator;
import university.research.PaperPagesComparator;
import university.research.ResearchPaper;
import university.research.Researcher;
import university.research.ResearcherRole;
import university.users.Admin;
import university.users.Manager;
import university.users.ManagerType;
import university.users.Student;
import university.users.Teacher;
import university.users.TeacherTitle;
import university.users.User;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class DataManager {
    private static final String FILE_PATH = "university_data.dat";
    private static DataManager instance;

    private final List<User> users = new ArrayList<>();
    private final List<Course> courses = new ArrayList<>();
    private final List<Room> rooms = new ArrayList<>();
    private final List<School> schools = new ArrayList<>();
    private final List<LogEntry> logs = new ArrayList<>();

    private DataManager() {
    }

    public static DataManager getInstance() {
        if (instance == null) {
            instance = new DataManager();
        }
        return instance;
    }

    public void load() {
        File file = new File(FILE_PATH);
        if (!file.exists()) {
            seedDemoData();
            return;
        }

        try (ObjectInputStream input = new ObjectInputStream(new FileInputStream(file))) {
            DataStore store = (DataStore) input.readObject();
            users.clear();
            courses.clear();
            rooms.clear();
            schools.clear();
            logs.clear();
            users.addAll(store.users);
            courses.addAll(store.courses);
            if (store.rooms != null) rooms.addAll(store.rooms);
            schools.addAll(store.schools);
            logs.addAll(store.logs);
            if (users.isEmpty() || courses.isEmpty() || rooms.isEmpty()) {
                seedDemoData();
            }
        } catch (IOException | ClassNotFoundException e) {
            seedDemoData();
            addLog("Data file could not be loaded, demo data was created.");
        }
    }

    public void save() {
        try (ObjectOutputStream output = new ObjectOutputStream(new FileOutputStream(FILE_PATH))) {
            output.writeObject(new DataStore(users, courses, rooms, schools, logs));
        } catch (IOException e) {
            System.out.println("Could not save data: " + e.getMessage());
        }
    }

    public boolean addUser(User user) {
        if (user == null || getUserById(user.getId()) != null) {
            return false;
        }
        return users.add(user);
    }

    public boolean removeUser(String id) {
        return users.removeIf(user -> user.getId().equals(id));
    }

    public boolean addCourse(Course course) {
        if (course == null || getCourseByCode(course.getCourseCode()) != null) {
            return false;
        }
        return courses.add(course);
    }

    public boolean addRoom(Room room) {
        if (room == null || rooms.contains(room)) {
            return false;
        }
        return rooms.add(room);
    }

    public void addLog(String details) {
        logs.add(new LogEntry("system", ActionType.LOGIN, details));
    }

    public void addLog(User user, ActionType action, String details) {
        logs.add(new LogEntry(user == null ? "system" : user.getId(), action, details));
    }

    public List<User> getUsers() {
        return users;
    }

    public List<Course> getCourses() {
        return courses;
    }

    public List<Room> getRooms() {
        return rooms;
    }

    public List<School> getSchools() {
        return schools;
    }

    public List<String> getLogs() {
        return logs.stream().map(LogEntry::toString).collect(Collectors.toList());
    }

    public Course getCourseByCode(String code) {
        if (code == null) return null;
        return courses.stream()
                .filter(course -> code.equalsIgnoreCase(course.getCourseCode()))
                .findFirst()
                .orElse(null);
    }

    public User getUserById(String id) {
        if (id == null) return null;
        return users.stream()
                .filter(user -> id.equals(user.getId()))
                .findFirst()
                .orElse(null);
    }

    public List<Researcher> getResearchers() {
        return users.stream()
                .filter(user -> user instanceof Researcher)
                .map(user -> (Researcher) user)
                .collect(Collectors.toList());
    }

    public void printAllResearchPapers(Comparator<ResearchPaper> comparator) {
        getResearchers().stream()
                .flatMap(researcher -> researcher.getPapers().stream())
                .sorted(comparator)
                .forEach(System.out::println);
    }

    public Researcher getTopCitedResearcherOfYear(int year) {
        return getResearchers().stream()
                .max(Comparator.comparingInt(researcher -> researcher.getPapers().stream()
                        .filter(paper -> paper.getPublicationDate().getYear() == year)
                        .mapToInt(ResearchPaper::getCitations)
                        .sum()))
                .orElse(null);
    }

    public Researcher getTopCitedResearcherOfSchool(School school) {
        return getResearchers().stream()
                .filter(researcher -> researcher instanceof ResearcherRole)
                .filter(researcher -> school.equals(((ResearcherRole) researcher).getSchool()))
                .max(Comparator.comparingInt(researcher -> researcher.getPapers().stream()
                        .mapToInt(ResearchPaper::getCitations)
                        .sum()))
                .orElse(null);
    }

    public void printResearchMenuHelp() {
        System.out.println("1 - by date, 2 - by citations, 3 - by pages");
    }

    public Lesson generateLesson(Course course, Teacher teacher, LessonType type,
                                 DayOfWeek day, LocalTime start, LocalTime end,
                                 int expectedStudents) {
        ScheduleGenerator generator = new ScheduleGenerator(courses, rooms);
        return generator.generateLesson(course, teacher, type, day, start, end, expectedStudents);
    }

    public Comparator<ResearchPaper> paperComparatorByChoice(String choice) {
        if ("2".equals(choice)) return new PaperCitationsComparator().reversed();
        if ("3".equals(choice)) return new PaperPagesComparator().reversed();
        return new PaperDateComparator().reversed();
    }

    private void seedDemoData() {
        users.clear();
        courses.clear();
        rooms.clear();
        schools.clear();
        logs.clear();

        School site = new School("SITE", "School of IT and Engineering");
        Department cs = new Department("CS", "Computer Science", site);
        site.addDepartment(cs);
        Major software = new Major("SE", "Software Engineering", site);

        Course oop = new Course("CSCI2106", "Object-Oriented Programming and Design", 5, software, 2);
        Course researchMethods = new Course("RES4001", "Research Methods", 4, software, 4);
        Room lectureHall = new Room("B-101", "Main", "101", 120, RoomType.LECTURE_HALL);
        Room labRoom = new Room("B-204", "Main", "204", 30, RoomType.LAB);
        Room classroom = new Room("B-305", "Main", "305", 45, RoomType.CLASSROOM);

        Admin admin = new Admin("admin", "System Admin", "admin", "admin@kbtu.kz", cs);
        Manager manager = new Manager("m1", "OR Manager", "manager",
                "manager@kbtu.kz", "Office Registrar", cs, ManagerType.OR_MANAGER);
        Teacher teacher = new Teacher("t1", "Senior Lecturer", "teacher",
                "teacher@kbtu.kz", "Lecturer", cs, TeacherTitle.SENIOR_LECTURER);
        Teacher professorBase = new Teacher("p1", "Professor Shamoi", "professor",
                "professor@kbtu.kz", "Professor", cs, TeacherTitle.PROFESSOR);
        ResearcherRole professor = new ResearcherRole(professorBase);
        Student student = new Student("s1", "student", "student", "student@kbtu.kz", software, 4);

        ResearchPaper paper1 = new ResearchPaper(
                "Research-Oriented University Information System",
                new ArrayList<>(), "KBTU OOP Journal", 12,
                LocalDate.of(2026, 4, 12), "10.1000/oop.2026.001", 8);
        ResearchPaper paper2 = new ResearchPaper(
                "Course Registration and Academic Analytics",
                new ArrayList<>(), "Student Research Review", 9,
                LocalDate.of(2025, 12, 5), "10.1000/oop.2025.002", 4);
        ResearchPaper paper3 = new ResearchPaper(
                "Research Supervision Rules for Bachelor Students",
                new ArrayList<>(), "Education Systems", 7,
                LocalDate.of(2026, 2, 20), "10.1000/oop.2026.003", 3);
        professor.addPaper(paper1);
        professor.addPaper(paper2);
        professor.addPaper(paper3);

        manager.assignCourseToTeacher(oop, teacher);
        manager.assignCourseToTeacher(researchMethods, professorBase);
        courses.add(oop);
        courses.add(researchMethods);
        rooms.add(lectureHall);
        rooms.add(labRoom);
        rooms.add(classroom);
        generateLesson(oop, teacher, LessonType.LECTURE,
                DayOfWeek.MONDAY, LocalTime.of(9, 0), LocalTime.of(10, 50), 80);
        generateLesson(oop, teacher, LessonType.PRACTICE,
                DayOfWeek.WEDNESDAY, LocalTime.of(11, 0), LocalTime.of(12, 50), 25);
        generateLesson(researchMethods, professorBase, LessonType.LECTURE,
                DayOfWeek.MONDAY, LocalTime.of(9, 0), LocalTime.of(10, 50), 35);
        Enrollment enrollment = new Enrollment(student, oop);
        manager.approveEnrollment(enrollment);
        enrollment.setMark(new Mark(27, 28, 35));

        users.add(admin);
        users.add(manager);
        users.add(teacher);
        users.add(professor);
        users.add(student);
        schools.add(site);
        addLog("Demo data created. Logins: admin/admin, manager/manager, teacher/teacher, professor/professor, student/student.");
    }

    private static class DataStore implements Serializable {
        private static final long serialVersionUID = 1L;

        private final List<User> users;
        private final List<Course> courses;
        private final List<Room> rooms;
        private final List<School> schools;
        private final List<LogEntry> logs;

        private DataStore(List<User> users, List<Course> courses, List<Room> rooms, List<School> schools, List<LogEntry> logs) {
            this.users = new ArrayList<>(users);
            this.courses = new ArrayList<>(courses);
            this.rooms = new ArrayList<>(rooms);
            this.schools = new ArrayList<>(schools);
            this.logs = new ArrayList<>(logs);
        }
    }
}
