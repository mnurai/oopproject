package university.academic;

import university.users.Employee;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class School implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private String name;
    private Employee dean;
    private List<Department> departments;

    public School() {
        this("", "");
    }

    public School(String id, String name) {
        this.id = id;
        this.name = name;
        this.departments = new ArrayList<>();
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public Employee getDean() { return dean; }
    public void setDean(Employee dean) { this.dean = dean; }

    public boolean addDepartment(Department dep) {
        if (dep == null || departments.contains(dep)) return false;
        return departments.add(dep);
    }

    public List<Department> getDepartments() {
        return departments;
    }

    @Override
    public String toString() {
        return name + " (" + id + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof School)) return false;
        School school = (School) o;
        return Objects.equals(id, school.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
