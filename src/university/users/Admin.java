package university.users;

import university.academic.Department;
import university.data.DataManager;
import university.exceptions.InvalidInputException;
import university.logging.ActionType;
import university.validation.InputValidator;

import java.util.Scanner;

public class Admin extends Employee {
    private static final long serialVersionUID = 1L;

    public Admin(String id, String username, String password, String email, Department department) {
        super(id, username, password, email, "Administrator", department);
    }

    @Override
    public void executeMenu(Scanner scanner) {
        while (true) {
            System.out.println("\n--- Admin Menu ---");
            System.out.println("1. Create User");
            System.out.println("2. View Users");
            System.out.println("3. Remove User");
            System.out.println("4. View Logs");
            System.out.println("5. Exit");
            String choice;
            try {
                choice = InputValidator.readMenuChoice(scanner, 1, 5);
            } catch (InvalidInputException e) {
                System.out.println("Invalid input: " + e.getMessage());
                continue;
            }
            if (choice.equals("5")) break;

            try {
                if (choice.equals("1")) {
                    System.out.println("Types: student, teacher, professor, manager, admin");
                    String type = InputValidator.readOneOf(scanner, "Enter Type: ", "User type",
                            "student", "teacher", "professor", "manager", "admin");
                    String id = InputValidator.readIdentifier(scanner, "Enter ID: ", "User ID");
                    String username = InputValidator.readRequired(scanner, "Enter Username: ", "Username");
                    String pass = InputValidator.readRequired(scanner, "Enter Password: ", "Password");

                    User user = UserFactory.createUser(type, id, pass, username);
                    if (DataManager.getInstance().addUser(user)) {
                        DataManager.getInstance().addLog(this, ActionType.LOGIN, "Admin created user: " + id);
                        System.out.println("User created successfully.");
                    } else {
                        System.out.println("Could not create user. Check type or duplicate ID.");
                    }
                } else if (choice.equals("2")) {
                    DataManager.getInstance().getUsers().forEach(System.out::println);
                } else if (choice.equals("3")) {
                    String id = InputValidator.readIdentifier(scanner, "Enter user ID: ", "User ID");
                    if (DataManager.getInstance().removeUser(id)) {
                        System.out.println("User removed.");
                    } else {
                        System.out.println("User not found.");
                    }
                } else if (choice.equals("4")) {
                    DataManager.getInstance().getLogs().forEach(System.out::println);
                }
            } catch (InvalidInputException e) {
                System.out.println("Invalid input: " + e.getMessage());
            }
        }
    }
}
