package university.validation;

import university.exceptions.InvalidInputException;

import java.util.Scanner;

public final class InputValidator {
    private InputValidator() {
    }

    public static String readRequired(Scanner scanner, String prompt, String fieldName)
            throws InvalidInputException {
        while (true) {
            System.out.print(prompt);
            String value = scanner.nextLine().trim();
            if (!value.isEmpty()) {
                return value;
            }
            printRetry(fieldName + " cannot be empty.");
        }
    }

    public static String readIdentifier(Scanner scanner, String prompt, String fieldName)
            throws InvalidInputException {
        while (true) {
            String value = readRequired(scanner, prompt, fieldName);
            if (value.matches("[A-Za-z0-9_-]+")) {
                return value;
            }
            printRetry(fieldName + " can contain only letters, digits, '_' and '-'.");
        }
    }

    public static String readMenuChoice(Scanner scanner, int min, int max)
            throws InvalidInputException {
        return String.valueOf(readIntInRange(scanner, "Choose: ", "Menu choice", min, max));
    }

    public static int readIntInRange(Scanner scanner, String prompt, String fieldName, int min, int max)
            throws InvalidInputException {
        while (true) {
            String value = readRequired(scanner, prompt, fieldName);
            try {
                int number = Integer.parseInt(value);
                if (number >= min && number <= max) {
                    return number;
                }
                printRetry(fieldName + " must be between " + min + " and " + max + ".");
            } catch (NumberFormatException e) {
                printRetry(fieldName + " must be a whole number.");
            }
        }
    }

    public static double readDoubleInRange(Scanner scanner, String prompt, String fieldName, double min, double max)
            throws InvalidInputException {
        while (true) {
            String value = readRequired(scanner, prompt, fieldName);
            try {
                double number = Double.parseDouble(value);
                if (number >= min && number <= max) {
                    return number;
                }
                printRetry(fieldName + " must be between " + format(min) + " and " + format(max) + ".");
            } catch (NumberFormatException e) {
                printRetry(fieldName + " must be a number.");
            }
        }
    }

    public static <T extends Enum<T>> T readEnum(Scanner scanner, String prompt, Class<T> enumType, String fieldName)
            throws InvalidInputException {
        while (true) {
            String value = readRequired(scanner, prompt, fieldName).toUpperCase();
            try {
                return Enum.valueOf(enumType, value);
            } catch (IllegalArgumentException e) {
                printRetry(fieldName + " has invalid value: " + value + ".");
            }
        }
    }

    public static String readOneOf(Scanner scanner, String prompt, String fieldName, String... allowedValues)
            throws InvalidInputException {
        while (true) {
            String value = readRequired(scanner, prompt, fieldName).toLowerCase();
            for (String allowedValue : allowedValues) {
                if (value.equals(allowedValue)) {
                    return value;
                }
            }
            printRetry(fieldName + " must be one of: " + String.join(", ", allowedValues) + ".");
        }
    }

    private static void printRetry(String message) {
        System.out.println("Invalid input: " + message + " Please enter again.");
    }

    private static String format(double value) {
        if (value == (long) value) {
            return String.valueOf((long) value);
        }
        return String.valueOf(value);
    }
}
