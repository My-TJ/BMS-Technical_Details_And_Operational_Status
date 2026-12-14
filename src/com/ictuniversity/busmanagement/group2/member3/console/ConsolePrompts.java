package com.ictuniversity.busmanagement.group2.console;

import java.util.Scanner;

/** Centralizes repeated console prompts and re-entry behavior. */
public class ConsolePrompts {
    public static int readNumberInRange(Scanner input, String message, int minimum, int maximum) {
        while (true) {
            System.out.print(message);
            Integer number = InputValidator.parseInteger(input.nextLine());
            if (number != null && number >= minimum && number <= maximum) {
                return number;
            }
            System.out.println("Please enter a whole number from " + minimum + " to " + maximum + ".");
        }
    }

    public static String promptDate(Scanner input, String message) {
        while (true) {
            System.out.print(message);
            String text = input.nextLine().trim();
            if (InputValidator.isValidDate(text)) {
                return text;
            }
            System.out.println("Please enter a valid date in DD/MM/YYYY format (for example, 25/12/2026).");
        }
    }

    public static String promptNonEmpty(Scanner input, String message) {
        while (true) {
            System.out.print(message);
            String text = input.nextLine().trim();
            if (InputValidator.isNonEmpty(text)) {
                return text;
            }
            System.out.println("This field cannot be empty. Type 'Pending confirmation' if unavailable.");
        }
    }
}
