package com.ictuniversity.busmanagement.group2.console;

import java.util.Scanner;

/** Centralizes repeated console prompts and re-entry behavior. */
public class ConsolePrompts {
    public static int readNumberInRange(Scanner input, String message, int minimum, int maximum) {
        while (true) {
            System.out.print(message);
            Integer number = InputValidator.parseInteger(input.nextLine());
            if (number != null && number >= minimum && number <= maximum) return number;
            System.out.println("Please enter a whole number from " + minimum + " to " + maximum + ".");
        }
    }

    public static String promptDate(Scanner input, String message) {
        while (true) {
            System.out.print(message);
            String text = input.nextLine().trim();
            if (text.equalsIgnoreCase("cancel")) return null;
            if (InputValidator.isValidDate(text)) return text;
            System.out.println("Please enter a valid date in DD/MM/YYYY format, or 'cancel'.");
        }
    }

    public static String promptNonEmpty(Scanner input, String message) {
        while (true) {
            System.out.print(message);
            String text = input.nextLine().trim();
            if (text.equalsIgnoreCase("cancel")) return null;
            if (InputValidator.isNonEmpty(text)) return text;
            System.out.println("This field cannot be empty. Enter 'cancel' or a value.");
        }
    }

    public static boolean confirm(Scanner input, String message) {
        while (true) {
            System.out.print(message + " (yes/no): ");
            String value = input.nextLine().trim();
            if (value.equalsIgnoreCase("yes") || value.equalsIgnoreCase("y")) return true;
            if (value.equalsIgnoreCase("no") || value.equalsIgnoreCase("n")) return false;
            System.out.println("Please enter yes or no.");
        }
    }
}
