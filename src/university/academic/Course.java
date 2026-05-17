package university.academic;
 
import university.users.Teacher;
import university.users.Student;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Course implements Serializable, Comparable<Course> {
    private static final long serialVersionUID = 1L;

    private String id;
    private String courseCode;
    private String courseName;
    private int credits;
    private int minYear;
    private boolean isActive;
    private Major major;
    private List<Teacher> instructors;
    private List<Student> registeredStudents;
    private List<Enrollment> pendingEnrollments;
    private List<Enrollment> approvedEnrollments;
    private List<Lesson> lessons;

    public Course(String courseCode, String courseName, int credits) {
        this(courseCode, courseName, credits, null, 1);
    }

    public Course(String courseCode, String courseName, int credits, Major major, int minYear) {
        this.id = courseCode;
        this.courseCode = courseCode;
        this.courseName = courseName;
        this.credits = credits;
        this.major = major;
        this.minYear = minYear;
        this.isActive = true;
        this.instructors = new ArrayList<>();
        this.registeredStudents = new ArrayList<>();
        this.pendingEnrollments = new ArrayList<>();
        this.approvedEnrollments = new ArrayList<>();
        this.lessons = new ArrayList<>();
    }

    public String getId() { return id; }
    public String getCourseCode() { return courseCode; }
    public String getCourseName() { return courseName; }
    public int getCredits() { return credits; }
    public int getMinYear() { return minYear; }
    public boolean isActive() { return isActive; }
    public Major getMajor() { return major; }
    public List<Teacher> getInstructors() { return instructors; }
    public List<Lesson> getLessons() { return lessons; }
    
    public List<Student> getRegisteredStudents() { return registeredStudents; }
    public List<Enrollment> getPendingEnrollments() { return pendingEnrollments; }
    public List<Enrollment> getApprovedEnrollments() { return approvedEnrollments; }
    
    public void addInstructor(Teacher t) { 
        if (!instructors.contains(t)) instructors.add(t); 
    }
    public boolean addPendingEnrollment(Enrollment e) {
        if (e == null || registeredStudents.contains(e.getStudent()) || pendingEnrollments.contains(e)) {
            return false;
        }
        return pendingEnrollments.add(e);
    }
    public void registerStudent(Student s) { 
        if (!registeredStudents.contains(s)) registeredStudents.add(s); 
    }
    public void addApprovedEnrollment(Enrollment e) {
        if (!approvedEnrollments.contains(e)) approvedEnrollments.add(e);
    }
    public void addLesson(Lesson lesson) {
        if (!lessons.contains(lesson)) lessons.add(lesson);
    }
    public void clearPending() { pendingEnrollments.clear(); }

    public boolean isAvailableFor(Student student) {
        if (student == null || !isActive) return false;
        if (major != null && !major.equals(student.getMajor())) return false;
        return student.getYear() >= minYear;
    }

    public boolean hasStudent(Student student) {
        return registeredStudents.contains(student);
    }

    public boolean hasPendingEnrollment(Student student) {
        return pendingEnrollments.stream().anyMatch(enrollment -> enrollment.getStudent().equals(student));
    }

    @Override
    public int compareTo(Course other) {
        return courseCode.compareToIgnoreCase(other.courseCode);
    }

    @Override
    public String toString() {
        return courseCode + " - " + courseName + " (" + credits + " credits)";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Course course = (Course) o;
        return Objects.equals(courseCode, course.courseCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(courseCode);
    }
}
