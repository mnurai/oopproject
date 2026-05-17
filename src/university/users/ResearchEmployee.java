package university.users;

import university.academic.Department;
import university.data.DataManager;
import university.research.Researcher;

import java.util.Scanner;

public class ResearchEmployee extends Employee {
    private static final long serialVersionUID = 1L;

    public ResearchEmployee(String id, String username, String password,
                            String email, Department department) {
        super(id, username, password, email, "Research Fellow", department);
    }

    @Override
    public void executeMenu(Scanner scanner) {
        User user = DataManager.getInstance().getUserById(getId());
        if (user instanceof Researcher) {
            Researcher researcher = (Researcher) user;
            System.out.println("\n--- Researcher Profile ---");
            System.out.println("Name: " + getName());
            System.out.println("H-index: " + researcher.calculateHIndex());
            System.out.println("Papers:");
            researcher.getPapers().forEach(System.out::println);
        } else {
            System.out.println("Research profile is not available.");
        }
    }
}
