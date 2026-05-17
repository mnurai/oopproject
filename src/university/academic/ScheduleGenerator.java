package university.academic;

import university.users.Teacher;

import java.io.Serializable;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.List;

public class ScheduleGenerator implements Serializable {
    private static final long serialVersionUID = 1L;

    private List<Course> courses;
    private List<Room> rooms;

    public ScheduleGenerator(List<Course> courses, List<Room> rooms) {
        this.courses = courses;
        this.rooms = rooms;
    }

    public Lesson generateLesson(Course course, Teacher teacher, LessonType lessonType,
                                 DayOfWeek day, LocalTime start, LocalTime end,
                                 int expectedStudents) {
        Room room = rooms.stream()
                .filter(r -> r.isSuitableFor(lessonType))
                .filter(r -> r.getCapacity() >= expectedStudents)
                .filter(r -> countRoomLoad(r, day, start, end) == 0)
                .min(Comparator
                        .comparingInt((Room r) -> countRoomLoad(r, day, start, end))
                        .thenComparingInt(Room::getCapacity))
                .orElse(null);

        if (room == null || hasTeacherConflict(teacher, day, start, end)) {
            return null;
        }

        Lesson lesson = new Lesson(course.getCourseCode() + "-" + lessonType + "-" + day,
                lessonType, course, teacher, room, day, start, end);
        course.addLesson(lesson);
        return lesson;
    }

    public int countRoomLoad(Room room, DayOfWeek day, LocalTime start, LocalTime end) {
        int load = 0;
        for (Course course : courses) {
            for (Lesson lesson : course.getLessons()) {
                boolean sameRoom = lesson.getRoom().equals(room);
                boolean sameTime = lesson.getDayOfWeek() == day
                        && start.isBefore(lesson.getEndTime())
                        && end.isAfter(lesson.getStartTime());
                if (sameRoom && sameTime) {
                    load++;
                }
            }
        }
        return load;
    }

    private boolean hasTeacherConflict(Teacher teacher, DayOfWeek day, LocalTime start, LocalTime end) {
        for (Course course : courses) {
            for (Lesson lesson : course.getLessons()) {
                boolean sameTeacher = lesson.getTeacher().equals(teacher);
                boolean sameTime = lesson.getDayOfWeek() == day
                        && start.isBefore(lesson.getEndTime())
                        && end.isAfter(lesson.getStartTime());
                if (sameTeacher && sameTime) {
                    return true;
                }
            }
        }
        return false;
    }
}
