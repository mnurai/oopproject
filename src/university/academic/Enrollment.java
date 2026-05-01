package university.academic;

import university.users.Student;
import java.io.Serializable;

public class Enrollment implements Serializable {
    private static final long serialVersionUID = 1L;

    private Student student;
    private Course course;
    private EnrollmentStatus status;
    private Mark mark;
    private int attempt;

    public Enrollment(Student student, Course course) {
        this.student = student;
        this.course = course;
        this.status = EnrollmentStatus.PENDING;
        this.attempt = 1;
    }

    public Student getStudent() { return student; }
    public Course getCourse() { return course; }
    public EnrollmentStatus getStatus() { return status; }
    public Mark getMark() { return mark; }
    public int getAttempt() { return attempt; }
    
    public void setMark(Mark mark) { this.mark = mark; }

    public void approve() {
        this.status = EnrollmentStatus.APPROVED;
    }

    public void reject() {
        this.status = EnrollmentStatus.REJECTED;
    }

    public double getFinalGrade() {
        return mark != null ? mark.getTotal() : 0.0;
    }

    @Override
    public String toString() {
        return student.getName() + " -> " + course.getCourseCode() + " (" + status + ")";
    }
}
