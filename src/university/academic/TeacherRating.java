package university.academic;

import university.users.Student;
import university.users.Teacher;

import java.io.Serializable;
import java.util.UUID;

public class TeacherRating implements Serializable {
    private static final long serialVersionUID = 1L;

    private String ratingId;
    private Student student;
    private Teacher teacher;
    private int score;
    private String comment;

    public TeacherRating() {
        this(null, null, 0, "");
    }

    public TeacherRating(Student student, Teacher teacher, int score, String comment) {
        this.ratingId = UUID.randomUUID().toString();
        this.student = student;
        this.teacher = teacher;
        this.score = score;
        this.comment = comment;
    }

    public boolean isValid() {
        return student != null && teacher != null && score >= 1 && score <= 5;
    }

    @Override
    public String toString() {
        return "Rating " + score + "/5 from " +
                (student == null ? "unknown" : student.getName()) +
                " to " + (teacher == null ? "unknown" : teacher.getName()) +
                ": " + comment;
    }
}
