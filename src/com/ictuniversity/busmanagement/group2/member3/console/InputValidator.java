package com.ictuniversity.busmanagement.group2.console;

import java.text.ParsePosition;
import java.text.SimpleDateFormat;

/** Console-safe parsing helpers for menu, text, and date input. */
public class InputValidator {
    public static Integer parseInteger(String value) {
        try {
            return Integer.valueOf(value.trim());
        } catch (Exception exception) {
            return null;
        }
    }

    public static boolean isValidDate(String value) {
        if (value == null || !value.matches("\\d{2}/\\d{2}/\\d{4}")) {
            return false;
        }
        SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy");
        format.setLenient(false);
        ParsePosition position = new ParsePosition(0);
        return format.parse(value, position) != null && position.getIndex() == value.length();
    }

    public static boolean isNonEmpty(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
