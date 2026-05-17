package university.data;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import university.academic.Course;
import university.academic.DayOfWeek;
import university.academic.Department;
import university.academic.Enrollment;
import university.academic.Lesson;
import university.academic.LessonType;
import university.academic.Major;
import university.academic.Mark;
import university.academic.Room;
import university.academic.RoomType;
import university.academic.ScheduleGenerator;
import university.academic.School;
import university.academic.TeacherRating;
import university.communication.Message;
import university.communication.News;
import university.communication.Request;
import university.comparators.PaperCitationsComparator;
import university.comparators.PaperDateComparator;
import university.comparators.PaperPagesComparator;
import university.logging.ActionType;
import university.logging.LogEntry;
import university.research.ResearchPaper;
import university.research.Researcher;
import university.research.ResearcherRole;
import university.users.Admin;
import university.users.Manager;
import university.users.ManagerType;
import university.users.ResearchEmployee;
import university.users.Student;
import university.users.Teacher;
import university.users.TeacherTitle;
import university.users.User;

public class DataManager {
    private static DataManager instance;

    private final List<User> users = new ArrayList<>();
    private final List<Course> courses = new ArrayList<>();
    private final List<Room> rooms = new ArrayList<>();
    private final List<School> schools = new ArrayList<>();
    private final List<LogEntry> logs = new ArrayList<>();
    private final List<Message> messages = new ArrayList<>();
    private final List<News> newsList = new ArrayList<>();
    private final List<Request> requests = new ArrayList<>();
    private final List<TeacherRating> teacherRatings = new ArrayList<>();

    private DataManager() {
    }

    public static DataManager getInstance() {
        if (instance == null) {
            instance = new DataManager();
        }
        return instance;
    }

    public void load() {
        seedDemoData();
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

    public boolean removeRoom(String roomId) {
        if (roomId == null) return false;
        return rooms.removeIf(room -> room.getRoomId().equalsIgnoreCase(roomId));
    }

    public Room getRoomById(String roomId) {
        if (roomId == null) return null;
        return rooms.stream()
                .filter(room -> room.getRoomId().equalsIgnoreCase(roomId))
                .findFirst()
                .orElse(null);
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

    public boolean addMessage(Message message) {
        return message != null && messages.add(message);
    }

    public List<Message> getMessages() {
        return Collections.unmodifiableList(messages);
    }

    public boolean addNews(News news) {
        return news != null && newsList.add(news);
    }

    public boolean removeNews(String newsId) {
        if (newsId == null) return false;
        return newsList.removeIf(news -> news.getNewsId().equals(newsId)
                || news.getShortId().equalsIgnoreCase(newsId));
    }

    public News getNewsById(String newsId) {
        if (newsId == null) return null;
        return newsList.stream()
                .filter(news -> news.getNewsId().equals(newsId)
                        || news.getShortId().equalsIgnoreCase(newsId))
                .findFirst()
                .orElse(null);
    }

    public List<News> getNewsList() {
        return Collections.unmodifiableList(newsList);
    }

    public boolean addRequest(Request request) {
        return request != null && requests.add(request);
    }

    public List<Request> getRequests() {
        return Collections.unmodifiableList(requests);
    }

    public boolean addTeacherRating(TeacherRating rating) {
        return rating != null && rating.isValid() && teacherRatings.add(rating);
    }

    public List<TeacherRating> getTeacherRatings() {
        return Collections.unmodifiableList(teacherRatings);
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
                .filter(researcher -> researcher.getPapers().stream()
                        .anyMatch(paper -> paper.getPublicationDate().getYear() == year))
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
        messages.clear();
        newsList.clear();
        requests.clear();
        teacherRatings.clear();

        School site = new School("SITE", "School of IT and Engineering");
        Department cs = new Department("CS", "Computer Science", site);
        site.addDepartment(cs);
        Major software = new Major("SE", "Software Engineering", site);

        Course oop = new Course("CSCI2106", "Object-Oriented Programming and Design", 5, software, 2);
        Course researchMethods = new Course("RES4001", "Research Methods", 4, software, 4);
        Course physicalEducation = new Course("PED1001", "Физическая культура", 4, software, 1);
        Course kazakhC2 = new Course("KAZ2002", "Профессиональный казахский язык (C2)", 5, software, 2);
        Course oopDesign = new Course("CSCI2107", "Объектно-ориентированное программирование и дизайн", 5, software, 2);
        Course networks = new Course("NET2101", "ИТ инфраструктура и Компьютерные сети", 6, software, 2);
        Course webDevelopment = new Course("WEB2201", "Web Разработка", 6, software, 2);
        Room lectureHall = new Room("B-101", "Main", "101", 120, RoomType.LECTURE_HALL);
        Room labRoom = new Room("B-204", "Main", "204", 30, RoomType.LAB);
        Room classroom = new Room("B-305", "Main", "305", 45, RoomType.CLASSROOM);
        Room classroom2 = new Room("B-306", "Main", "306", 35, RoomType.CLASSROOM);
        Room classroom3 = new Room("B-307", "Main", "307", 40, RoomType.CLASSROOM);
        Room labRoom2 = new Room("B-205", "Main", "205", 28, RoomType.LAB);
        Room lectureHall2 = new Room("B-201", "Main", "201", 90, RoomType.LECTURE_HALL);

        Admin admin = new Admin("admin", "System Admin", "admin", "admin@kbtu.kz", cs);
        Manager manager = new Manager("m1", "OR Manager", "manager",
                "manager@kbtu.kz", "Office Registrar", cs, ManagerType.OR_MANAGER);
        Manager dean = new Manager("d1", "Dean of SITE", "dean",
                "dean@kbtu.kz", "Dean", cs, ManagerType.DEAN);
        site.setDean(dean);
        Teacher teacher = new Teacher("t1", "Aigerim Saparova", "teacher",
                "teacher@kbtu.kz", "Lecturer", cs, TeacherTitle.SENIOR_LECTURER);
        Teacher professorBase = new Teacher("p1", "Professor Shamoi", "professor",
                "professor@kbtu.kz", "Professor", cs, TeacherTitle.PROFESSOR);
        ResearcherRole professor = new ResearcherRole(professorBase);
        ResearcherRole pureResearcher = new ResearcherRole(new ResearchEmployee(
                "r1", "Dana Researcher", "researcher", "researcher@kbtu.kz", cs));
        Student student = new Student("s1", "student", "student", "student@kbtu.kz", software, 4);
        ResearcherRole studentResearcher = new ResearcherRole(student);
        Student secondYearStudent = new Student("s2", "Aruzhan Nurlybek", "student2", "s2@kbtu.kz", software, 2);
        Student thirdYearStudent = new Student("s3", "Miras Tulegen", "student3", "s3@kbtu.kz", software, 3);
        Student fourthYearWithoutSupervisor = new Student("s4", "Dias Karim", "student4", "s4@kbtu.kz", software, 4);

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
        ResearchPaper paper4 = new ResearchPaper(
                "Undergraduate Research in Course Registration Systems",
                new ArrayList<>(), "Student Research Review", 6,
                LocalDate.of(2026, 3, 15), "10.1000/oop.2026.004", 2);
        ResearchPaper paper5 = new ResearchPaper(
                "Independent Research Analytics for Universities",
                new ArrayList<>(), "Applied Research Journal", 11,
                LocalDate.of(2026, 1, 18), "10.1000/oop.2026.005", 5);
        professor.addPaper(paper1);
        professor.addPaper(paper2);
        professor.addPaper(paper3);
        studentResearcher.addPaper(paper4);
        pureResearcher.addPaper(paper5);
        try {
            student.setSupervisor(professor);
        } catch (Exception e) {
            addLog("Could not assign demo research supervisor: " + e.getMessage());
        }

        manager.assignCourseToTeacher(oop, teacher);
        manager.assignCourseToTeacher(researchMethods, professorBase);
        manager.assignCourseToTeacher(physicalEducation, teacher);
        manager.assignCourseToTeacher(kazakhC2, teacher);
        manager.assignCourseToTeacher(oopDesign, teacher);
        manager.assignCourseToTeacher(networks, professorBase);
        manager.assignCourseToTeacher(webDevelopment, teacher);
        courses.add(oop);
        courses.add(researchMethods);
        courses.add(physicalEducation);
        courses.add(kazakhC2);
        courses.add(oopDesign);
        courses.add(networks);
        courses.add(webDevelopment);
        rooms.add(lectureHall);
        rooms.add(labRoom);
        rooms.add(classroom);
        rooms.add(classroom2);
        rooms.add(classroom3);
        rooms.add(labRoom2);
        rooms.add(lectureHall2);
        generateLesson(oop, teacher, LessonType.LECTURE,
                DayOfWeek.MONDAY, LocalTime.of(9, 0), LocalTime.of(10, 50), 80);
        generateLesson(oop, teacher, LessonType.PRACTICE,
                DayOfWeek.WEDNESDAY, LocalTime.of(11, 0), LocalTime.of(12, 50), 25);
        generateLesson(researchMethods, professorBase, LessonType.LECTURE,
                DayOfWeek.MONDAY, LocalTime.of(9, 0), LocalTime.of(10, 50), 35);
        generateLesson(kazakhC2, teacher, LessonType.PRACTICE,
                DayOfWeek.TUESDAY, LocalTime.of(10, 0), LocalTime.of(11, 50), 30);
        generateLesson(networks, professorBase, LessonType.LECTURE,
                DayOfWeek.THURSDAY, LocalTime.of(14, 0), LocalTime.of(15, 50), 70);
        generateLesson(webDevelopment, teacher, LessonType.PRACTICE,
                DayOfWeek.FRIDAY, LocalTime.of(9, 0), LocalTime.of(10, 50), 25);
        Enrollment enrollment = new Enrollment(student, oop);
        manager.approveEnrollment(enrollment);
        enrollment.setMark(new Mark(27, 28, 35));
        manager.approveEnrollment(new Enrollment(secondYearStudent, physicalEducation));
        manager.approveEnrollment(new Enrollment(secondYearStudent, kazakhC2));
        manager.approveEnrollment(new Enrollment(thirdYearStudent, networks));

        users.add(admin);
        users.add(manager);
        users.add(dean);
        users.add(teacher);
        users.add(professor);
        users.add(pureResearcher);
        users.add(studentResearcher);
        users.add(secondYearStudent);
        users.add(thirdYearStudent);
        users.add(fourthYearWithoutSupervisor);
        schools.add(site);
        addLog("Demo data created. Logins: admin/admin, m1/manager, d1/dean, t1/teacher, p1/professor, r1/researcher, s1/student.");
    }

}
