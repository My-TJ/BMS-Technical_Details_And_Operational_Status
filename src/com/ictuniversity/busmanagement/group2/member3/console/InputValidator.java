package com.ictuniversity.busmanagement.group2.console;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/** Console-safe parsing helpers for menu, text, and date input. */
public class InputValidator {
    /**
     * Parses a trimmed integer string.
     *
     * @param value string to parse
     * @return parsed {@link Integer}, or {@code null} if invalid or blank
     */
    public static Integer parseInteger(String value) {
        if (value == null || value.trim().isEmpty()) return null;
        try {
            return Integer.valueOf(value.trim());
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    /**
     * Checks whether a string is a valid strict {@code DD/MM/YYYY} date.
     *
     * @param value date string to validate
     * @return {@code true} if valid
     */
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

    /**
     * Checks whether a string is non-null and contains non-whitespace characters.
     *
     * @param value string to check
     * @return {@code true} if non-empty after trimming
     */
    public static boolean isNonEmpty(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
