package university.academic;

import university.users.User;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Schedule implements Serializable {
    private static final long serialVersionUID = 1L;

    private List<Lesson> lessons;
    private User owner;
    private Semester semester;

    public Schedule() {
        this(null, Semester.FALL);
    }

    public Schedule(User owner, Semester semester) {
        this.owner = owner;
        this.semester = semester;
        this.lessons = new ArrayList<>();
    }

    public boolean addLesson(Lesson lesson) {
        if (lesson == null || hasConflict(lesson)) return false;
        return lessons.add(lesson);
    }

    public boolean removeLesson(Lesson lesson) {
        return lessons.remove(lesson);
    }

    public boolean hasConflict(Lesson lesson) {
        return lessons.stream().anyMatch(existing -> existing.overlaps(lesson));
    }

    public List<Lesson> getLessons() {
        return lessons;
    }

    public void printSchedule() {
        lessons.forEach(System.out::println);
    }

    @Override
    public String toString() {
        return "Schedule{" +
                "owner=" + (owner == null ? "unassigned" : owner.getName()) +
                ", semester=" + semester +
                ", lessons=" + lessons.size() +
                '}';
    }
}
