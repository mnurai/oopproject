package university.users;

import university.academic.Department;

public abstract class Employee extends User {
    private String position;
    private Department department;

    public Employee(String id, String username, String password, String email, String position, Department department) {
        super(id, username, password, email);
        this.position = position;
        this.department = department;
    }

    public String getPosition() { return position; }
    public void setPosition(String position) { this.position = position; }

    public Department getDepartment() { return department; }
    public void setDepartment(Department department) { this.department = department; }
}