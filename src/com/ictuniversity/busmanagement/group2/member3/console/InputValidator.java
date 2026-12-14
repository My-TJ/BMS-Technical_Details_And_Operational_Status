package com.ictuniversity.busmanagement.group2.console;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/** Console-safe parsing helpers for menu, text, and date input. */
public class InputValidator {
    public static Integer parseInteger(String value) {
        if (value == null || value.trim().isEmpty()) return null;
        try {
            return Integer.valueOf(value.trim());
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    public static boolean isValidDate(String value) {
        if (value == null || !value.matches("\\d{2}/\\d{2}/\\d{4}")) return false;
        try {
            LocalDate.parse(value.trim(), DateTimeFormatter.ofPattern("dd/MM/uuuu")
                    .withResolverStyle(ResolverStyle.STRICT));
            return true;
        } catch (DateTimeParseException exception) {
            return false;
        }
    }

    public static boolean isNonEmpty(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
