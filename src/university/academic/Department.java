package university.academic;

import university.users.Student;
import university.users.Teacher;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Department implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private String name;
    private School school;
    private List<Teacher> teachers;
    private List<Student> students;

    public Department() {
        this("", "", null);
    }

    public Department(String id, String name, School school) {
        this.id = id;
        this.name = name;
        this.school = school;
        this.teachers = new ArrayList<>();
        this.students = new ArrayList<>();
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public School getSchool() { return school; }

    public boolean addTeacher(Teacher teacher) {
        if (teacher == null || teachers.contains(teacher)) return false;
        return teachers.add(teacher);
    }

    public boolean addStudent(Student student) {
        if (student == null || students.contains(student)) return false;
        return students.add(student);
    }

    public List<Teacher> getTeachers() {
        return teachers;
    }

    public List<Student> getStudents() {
        return students;
    }

    @Override
    public String toString() {
        return name + " (" + id + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Department)) return false;
        Department that = (Department) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
