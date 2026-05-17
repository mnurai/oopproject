package university.users;

import university.academic.Department;
import university.academic.Room;
import university.academic.RoomType;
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
            System.out.println("3. Update User");
            System.out.println("4. Remove User");
            System.out.println("5. View Logs");
            System.out.println("6. Manage Rooms");
            System.out.println("7. Exit");
            String choice;
            try {
                choice = InputValidator.readMenuChoice(scanner, 1, 7);
            } catch (InvalidInputException e) {
                System.out.println("Invalid input: " + e.getMessage());
                continue;
            }
            if (choice.equals("7")) break;

            try {
                if (choice.equals("1")) {
                    System.out.println("Types: student, student_researcher, teacher, teacher_researcher, professor, researcher, manager, dean, admin");
                    String type = InputValidator.readOneOf(scanner, "Enter Type: ", "User type",
                            "student", "student_researcher", "teacher", "teacher_researcher",
                            "professor", "researcher", "manager", "dean", "admin");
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
                    User user = DataManager.getInstance().getUserById(id);
                    if (user == null) {
                        System.out.println("User not found.");
                        continue;
                    }
                    String email = InputValidator.readRequired(scanner, "New email: ", "Email");
                    Status status = InputValidator.readEnum(scanner, "Status (ACTIVE/BLOCKED): ",
                            Status.class, "Status");
                    user.setEmail(email);
                    user.setStatus(status);
                    System.out.println("User updated.");
                } else if (choice.equals("4")) {
                    String id = InputValidator.readIdentifier(scanner, "Enter user ID: ", "User ID");
                    if (DataManager.getInstance().removeUser(id)) {
                        System.out.println("User removed.");
                    } else {
                        System.out.println("User not found.");
                    }
                } else if (choice.equals("5")) {
                    DataManager.getInstance().getLogs().forEach(System.out::println);
                } else if (choice.equals("6")) {
                    manageRooms(scanner);
                }
            } catch (InvalidInputException e) {
                System.out.println("Invalid input: " + e.getMessage());
            }
        }
    }

    private void manageRooms(Scanner scanner) throws InvalidInputException {
        while (true) {
            System.out.println("1. List Rooms");
            System.out.println("2. Add Room");
            System.out.println("3. Update Room");
            System.out.println("4. Delete Room");
            System.out.println("5. Back");
            String choice = InputValidator.readMenuChoice(scanner, 1, 5);

            if (choice.equals("1")) {
                DataManager.getInstance().getRooms().forEach(System.out::println);
            } else if (choice.equals("2")) {
                String roomId = InputValidator.readIdentifier(scanner, "Room ID: ", "Room ID");
                String building = InputValidator.readRequired(scanner, "Building: ", "Building");
                String number = InputValidator.readRequired(scanner, "Room number: ", "Room number");
                int capacity = InputValidator.readIntInRange(scanner, "Capacity: ",
                        "Capacity", 1, 500);
                RoomType type = InputValidator.readEnum(scanner,
                        "Room type (LECTURE_HALL/LAB/CLASSROOM): ", RoomType.class, "Room type");
                if (DataManager.getInstance().addRoom(new Room(roomId, building, number, capacity, type))) {
                    System.out.println("Room added.");
                } else {
                    System.out.println("Room already exists or data is invalid.");
                }
            } else if (choice.equals("3")) {
                String roomId = InputValidator.readIdentifier(scanner, "Room ID: ", "Room ID");
                Room room = DataManager.getInstance().getRoomById(roomId);
                if (room == null) {
                    System.out.println("Room not found.");
                    continue;
                }
                int capacity = InputValidator.readIntInRange(scanner, "New capacity: ",
                        "Capacity", 1, 500);
                RoomType type = InputValidator.readEnum(scanner,
                        "New room type (LECTURE_HALL/LAB/CLASSROOM): ", RoomType.class, "Room type");
                room.setCapacity(capacity);
                room.setRoomType(type);
                System.out.println("Room updated.");
            } else if (choice.equals("4")) {
                String roomId = InputValidator.readIdentifier(scanner, "Room ID: ", "Room ID");
                if (DataManager.getInstance().removeRoom(roomId)) {
                    System.out.println("Room deleted.");
                } else {
                    System.out.println("Room not found.");
                }
            } else if (choice.equals("5")) {
                return;
            }
        }
    }
}
