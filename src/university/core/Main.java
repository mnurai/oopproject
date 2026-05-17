package university.core;

import java.util.Scanner;
import university.auth.AuthService;
import university.data.DataManager;
import university.exceptions.InvalidInputException;
import university.users.User;
import university.validation.InputValidator;

public class Main {
    public static void main(String[] args) {
        DataManager data = DataManager.getInstance();
        data.load();

        Scanner scanner = new Scanner(System.in);
        System.out.println("=== Research-Oriented University System ===");

        while (true) {
            System.out.println("\n1. Login");
            System.out.println("2. Exit");
            String choice;
            try {
                choice = InputValidator.readMenuChoice(scanner, 1, 2);
            } catch (InvalidInputException e) {
                System.out.println("Invalid input: " + e.getMessage());
                continue;
            }

            if (choice.equals("2")) {
                System.out.println("Exiting. Runtime data is kept only while the program is running.");
                break;
            }

            if (choice.equals("1")) {
                String id;
                String pass;
                try {
                    id = InputValidator.readIdentifier(scanner, "Enter ID: ", "User ID");
                    pass = InputValidator.readRequired(scanner, "Enter Password: ", "Password");
                } catch (InvalidInputException e) {
                    System.out.println("Invalid input: " + e.getMessage());
                    continue;
                }

                User loggedIn = AuthService.authenticate(id, pass);

                if (loggedIn != null) {
                    System.out.println("Login successful! Welcome, " + loggedIn.getName());
                    data.addLog("User logged in: " + id);
                    loggedIn.executeMenu(scanner);
                } else {
                    System.out.println("Invalid ID or Password.");
                }
            }
        }
        scanner.close();
    }
}
