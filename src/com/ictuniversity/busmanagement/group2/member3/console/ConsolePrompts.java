package com.ictuniversity.busmanagement.group2.console;

import java.util.Scanner;

/** Centralizes repeated console prompts and re-entry behavior. */
public class ConsolePrompts {
    public static boolean isBack(String value) {
        return value != null
                && (value.trim().equalsIgnoreCase("back")
                    || value.trim().equalsIgnoreCase("cancel")
                    || value.trim().equals("0"));
    }

    public static int readNumberInRange(Scanner input, String message, int minimum, int maximum) {
        while (true) {
            System.out.print(ConsoleTheme.formatPrompt(message));
            Integer number = InputValidator.parseInteger(input.nextLine());
            if (number != null && number >= minimum && number <= maximum) return number;
            ConsoleTheme.printError("Please enter a whole number from " + minimum + " to " + maximum + ".");
        }
    }

    public static Integer readNumberInRangeOrBack(Scanner input, String message,
                                                   int minimum, int maximum) {
        while (true) {
            System.out.print(ConsoleTheme.formatPrompt(message));
            String text = input.nextLine().trim();
            if (isBack(text)) return null;
            Integer number = InputValidator.parseInteger(text);
            if (number != null && number >= minimum && number <= maximum) return number;
            ConsoleTheme.printError("Please enter a whole number from " + minimum + " to "
                    + maximum + ", or type 'back'.");
        }
    }

    public static String promptDate(Scanner input, String message) {
        while (true) {
            System.out.print(ConsoleTheme.formatPrompt(message));
            String text = input.nextLine().trim();
            if (isBack(text)) return null;
            if (InputValidator.isValidDate(text)) return text;
            ConsoleTheme.printError("Please enter a valid date in DD/MM/YYYY format, or 'cancel'.");
        }
    }

    public static String promptNonEmpty(Scanner input, String message) {
        while (true) {
            System.out.print(ConsoleTheme.formatPrompt(message));
            String text = input.nextLine().trim();
            if (isBack(text)) return null;
            if (InputValidator.isNonEmpty(text)) return text;
            ConsoleTheme.printWarning("This field cannot be empty. Enter 'cancel' or a value.");
        }
    }

    public static boolean confirm(Scanner input, String message) {
        while (true) {
            System.out.print(ConsoleTheme.formatPrompt(message + " (yes/no): "));
            String value = input.nextLine().trim();
            if (value.equalsIgnoreCase("yes") || value.equalsIgnoreCase("y")) return true;
            if (value.equalsIgnoreCase("no") || value.equalsIgnoreCase("n")) return false;
            ConsoleTheme.printWarning("Please enter yes or no.");
        }
    }

    public static String promptOptionalPath(Scanner input, String message, String defaultPath) {
        System.out.print(ConsoleTheme.formatPrompt(message));
        String value = input.nextLine().trim();
        if (value.isEmpty()) return defaultPath;
        if (isBack(value)) return null;
        return value;
    }

    public static void pauseForEnter(Scanner input) {
        System.out.println();
        System.out.print(ConsoleTheme.muted("  Press Enter to return to the main menu... "));
        System.out.flush();
        if (input.hasNextLine()) {
            input.nextLine();
        }
    }

    public static boolean pauseForNextPage(Scanner input, int currentPage, int totalPages) {
        System.out.println();
        System.out.print(ConsoleTheme.muted("  Page " + currentPage + "/" + totalPages
                + " - Press Enter for next page, or type 'back' to return: "));
        System.out.flush();
        if (!input.hasNextLine()) {
            return false;
        }
        return !isBack(input.nextLine());
    }
}
