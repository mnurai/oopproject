package university.academic;

import university.users.Teacher;
import java.io.Serializable;
import java.time.LocalTime;

public class Lesson implements Serializable {
    private static final long serialVersionUID = 1L;

    private String lessonId;
    private LessonType lessonType;
    private DayOfWeek dayOfWeek;
    private LocalTime startTime;
    private LocalTime endTime;
    private Room room;
    private Course course;
    private Teacher teacher;

    public Lesson(String lessonId, LessonType type, Course course, Teacher teacher, Room room, DayOfWeek day, LocalTime start, LocalTime end) {
        this.lessonId = lessonId;
        this.lessonType = type;
        this.course = course;
        this.teacher = teacher;
        this.room = room;
        this.dayOfWeek = day;
        this.startTime = start;
        this.endTime = end;
    }

    public LessonType getType() { return lessonType; }
    public DayOfWeek getDayOfWeek() { return dayOfWeek; }
    public LocalTime getStartTime() { return startTime; }
    public LocalTime getEndTime() { return endTime; }
    public Course getCourse() { return course; }
    public Teacher getTeacher() { return teacher; }
    public Room getRoom() { return room; }

    public boolean overlaps(Lesson other) {
        return dayOfWeek == other.dayOfWeek
                && startTime.isBefore(other.endTime)
                && endTime.isAfter(other.startTime);
    }

    @Override
    public String toString() {
        return lessonType + " " + course.getCourseCode() + " " + dayOfWeek +
                " " + startTime + "-" + endTime + " room " + room;
    }
}
