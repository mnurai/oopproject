package university.core;

import university.academic.Course;
import university.academic.Enrollment;
import university.comparators.PaperCitationsComparator;
import university.data.DataManager;
import university.exceptions.NonResearcherException;
import university.reports.MarksReport;
import university.research.ResearchProject;
import university.research.Researcher;
import university.research.ResearcherRole;
import university.users.Manager;
import university.users.Student;
import university.users.User;

public class Demo {
    public static void main(String[] args) {
        DataManager data = DataManager.getInstance();
        data.load();

        User studentUser = data.getUserById("s1");
        User managerUser = data.getUserById("m1");
        User professorUser = data.getUserById("p1");
        Course oop = data.getCourseByCode("CSCI2106");

        Student student = studentUser instanceof ResearcherRole
                ? (Student) ((ResearcherRole) studentUser).getBaseUser()
                : (Student) studentUser;
        Manager manager = (Manager) managerUser;
        Researcher professor = (Researcher) professorUser;

        System.out.println("Authenticated demo users: " + student.getName() + ", " + manager.getName());

        try {
            student.setSupervisor(professor);
            System.out.println("Supervisor assigned: " + professor.getResearcherName());
        } catch (Exception e) {
            System.out.println("Supervisor error: " + e.getMessage());
        }

        Enrollment enrollment = oop.getApprovedEnrollments().stream()
                .filter(record -> record.getStudent().equals(student))
                .findFirst()
                .orElseGet(() -> {
                    Enrollment newEnrollment = new Enrollment(student, oop);
                    manager.approveEnrollment(newEnrollment);
                    return newEnrollment;
                });
        enrollment.setMark(new university.academic.Mark(29, 28, 36));

        System.out.println("\nMarks report:");
        System.out.println(new MarksReport().generateFor(oop));

        System.out.println("\nGenerated schedule with room load/type:");
        oop.getLessons().forEach(System.out::println);

        System.out.println("\nProfessor papers by citations:");
        professor.printPapers(new PaperCitationsComparator().reversed());

        ResearchProject project = new ResearchProject("OOP University System", "Console demo project");
        professor.joinProject(project);
        ((Researcher) studentUser).joinProject(project);
        System.out.println("\nStudent researcher papers:");
        ((Researcher) studentUser).printPapers(new PaperCitationsComparator().reversed());
        try {
            project.addParticipant(managerUser);
        } catch (NonResearcherException e) {
            System.out.println("\nCustom exception works: " + e.getMessage());
        }
        System.out.println("Project: " + project);

        Researcher top = data.getTopCitedResearcherOfYear(2026);
        System.out.println("Top cited researcher of 2026: " +
                (top == null ? "not found" : top.getResearcherName()));
    }
}
