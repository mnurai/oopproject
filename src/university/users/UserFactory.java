package university.users;

import university.academic.Department;
import university.academic.Major;
import university.academic.School;
import university.research.ResearcherRole;

public class UserFactory {
    private static final School DEFAULT_SCHOOL = new School("SITE", "School of IT and Engineering");
    private static final Department DEFAULT_DEPARTMENT = new Department("CS", "Computer Science", DEFAULT_SCHOOL);
    private static final Major DEFAULT_MAJOR = new Major("SE", "Software Engineering", DEFAULT_SCHOOL);

    private UserFactory() {
    }

    public static User createUser(String type, String id, String password, String name) {
        if (type == null) return null;
        String email = id + "@kbtu.kz";

        switch (type.toLowerCase()) {
            case "student":
                return new Student(id, name, password, email, DEFAULT_MAJOR, 1);
            case "student_researcher":
                return new ResearcherRole(new Student(id, name, password, email, DEFAULT_MAJOR, 4));
            case "teacher":
                return new Teacher(id, name, password, email, "Lecturer",
                        DEFAULT_DEPARTMENT, TeacherTitle.LECTURER);
            case "teacher_researcher":
                return new ResearcherRole(new Teacher(id, name, password, email, "Lecturer",
                        DEFAULT_DEPARTMENT, TeacherTitle.LECTURER));
            case "professor":
                Teacher professor = new Teacher(id, name, password, email, "Professor",
                        DEFAULT_DEPARTMENT, TeacherTitle.PROFESSOR);
                return new ResearcherRole(professor);
            case "researcher":
                return new ResearcherRole(new ResearchEmployee(id, name, password, email,
                        DEFAULT_DEPARTMENT));
            case "manager":
                return new Manager(id, name, password, email, "OR Manager",
                        DEFAULT_DEPARTMENT, ManagerType.OR_MANAGER);
            case "dean":
                return new Manager(id, name, password, email, "Dean",
                        DEFAULT_DEPARTMENT, ManagerType.DEAN);
            case "admin":
                return new Admin(id, name, password, email, DEFAULT_DEPARTMENT);
            default:
                return null;
        }
    }
}
