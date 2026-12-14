package com.ictuniversity.busmanagement.group2.console;

import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Provides ANSI color styling, Unicode box-drawing glyphs with ASCII fallback,
 * and text layout helpers for the Group 2 console interface.
 */
public final class ConsoleTheme {
    public static final String RESET = "\u001B[0m";
    public static final String BOLD = "\u001B[1m";
    public static final String DIM = "\u001B[2m";

    public static final String CYAN = "\u001B[36m";
    public static final String BRIGHT_CYAN = "\u001B[1;96m";
    public static final String BRIGHT_BLUE = "\u001B[1;94m";
    public static final String BRIGHT_GREEN = "\u001B[1;92m";
    public static final String GREEN = "\u001B[32m";
    public static final String BRIGHT_YELLOW = "\u001B[1;93m";
    public static final String YELLOW = "\u001B[33m";
    public static final String BRIGHT_RED = "\u001B[1;91m";
    public static final String BRIGHT_WHITE = "\u001B[97m";
    public static final String MUTED = "\u001B[90m";

    private static final boolean ANSI_CURSOR_ENABLED = detectAnsiSupport();
    private static final boolean COLOR_ENABLED = detectColorSupport();
    private static final boolean UNICODE_ENABLED = detectUnicodeSupport();

    private ConsoleTheme() {
    }

    private static boolean detectAnsiSupport() {
        String term = System.getenv("TERM");
        if ("dumb".equalsIgnoreCase(term)) {
            return false;
        }
        String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        if (os.contains("win")) {
            return hasText(System.getenv("WT_SESSION"))
                    || hasText(System.getenv("ANSICON"))
                    || "ON".equalsIgnoreCase(System.getenv("ConEmuANSI"))
                    || hasText(System.getenv("TERM"))
                    || hasText(System.getenv("TERM_PROGRAM"))
                    || hasText(System.getenv("FORCE_COLOR"));
        }
        return true;
    }

    private static boolean detectColorSupport() {
        String noColor = System.getenv("NO_COLOR");
        if (noColor != null && !noColor.trim().isEmpty()) {
            return false;
        }
        return ANSI_CURSOR_ENABLED;
    }

    private static boolean detectUnicodeSupport() {
        if (hasText(System.getenv("WT_SESSION"))) {
            return true;
        }
        String charset = Charset.defaultCharset().name();
        return "UTF-8".equalsIgnoreCase(charset);
    }

    private static boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }

    public static boolean isColorEnabled() {
        return COLOR_ENABLED;
    }

    public static boolean isUnicodeEnabled() {
        return UNICODE_ENABLED;
    }

    /** Clears the visible terminal viewport to prevent scrollback clutter. */
    public static void clearScreen() {
        String noClear = System.getenv("BMS_NO_CLEAR");
        if (noClear != null && !noClear.trim().isEmpty()) {
            return;
        }
        if (ANSI_CURSOR_ENABLED) {
            System.out.print("\u001B[H\u001B[2J\u001B[3J");
            System.out.flush();
            return;
        }
        String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        if (os.contains("win") && System.console() != null) {
            try {
                new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor();
                return;
            } catch (Exception ignored) {
                // Fall back to spacing if cls fails.
            }
        }
        for (int i = 0; i < 40; i++) {
            System.out.println();
        }
    }

    // Box drawing and glyph accessors
    public static String dblTopLeft() { return UNICODE_ENABLED ? "╔" : "+"; }
    public static String dblTopRight() { return UNICODE_ENABLED ? "╗" : "+"; }
    public static String dblBotLeft() { return UNICODE_ENABLED ? "╚" : "+"; }
    public static String dblBotRight() { return UNICODE_ENABLED ? "╝" : "+"; }
    public static String dblHoriz() { return UNICODE_ENABLED ? "═" : "="; }
    public static String dblVert() { return UNICODE_ENABLED ? "║" : "|"; }
    public static String dblTeeRight() { return UNICODE_ENABLED ? "╠" : "+"; }
    public static String dblTeeLeft() { return UNICODE_ENABLED ? "╣" : "+"; }

    public static String topLeft() { return UNICODE_ENABLED ? "╭" : "+"; }
    public static String topRight() { return UNICODE_ENABLED ? "╮" : "+"; }
    public static String botLeft() { return UNICODE_ENABLED ? "╰" : "+"; }
    public static String botRight() { return UNICODE_ENABLED ? "╯" : "+"; }
    public static String horiz() { return UNICODE_ENABLED ? "─" : "-"; }
    public static String vert() { return UNICODE_ENABLED ? "│" : "|"; }
    public static String teeRight() { return UNICODE_ENABLED ? "├" : "+"; }
    public static String teeLeft() { return UNICODE_ENABLED ? "┤" : "+"; }
    public static String teeDown() { return UNICODE_ENABLED ? "┬" : "+"; }
    public static String teeUp() { return UNICODE_ENABLED ? "┴" : "+"; }
    public static String cross() { return UNICODE_ENABLED ? "┼" : "+"; }

    public static String tblTopLeft() { return UNICODE_ENABLED ? "┌" : "+"; }
    public static String tblTopRight() { return UNICODE_ENABLED ? "┐" : "+"; }
    public static String tblBotLeft() { return UNICODE_ENABLED ? "└" : "+"; }
    public static String tblBotRight() { return UNICODE_ENABLED ? "┘" : "+"; }

    public static String bullet() { return UNICODE_ENABLED ? "●" : "*"; }
    public static String openBullet() { return UNICODE_ENABLED ? "○" : "o"; }
    public static String checkMark() { return UNICODE_ENABLED ? "✔" : "[OK]"; }
    public static String crossMark() { return UNICODE_ENABLED ? "✖" : "[X]"; }
    public static String warnMark() { return UNICODE_ENABLED ? "▲" : "[!]"; }
    public static String infoMark() { return UNICODE_ENABLED ? "ℹ" : "[i]"; }
    public static String promptArrow() { return UNICODE_ENABLED ? "❯" : ">"; }
    public static String barFull() { return UNICODE_ENABLED ? "█" : "#"; }
    public static String barEmpty() { return UNICODE_ENABLED ? "░" : "-"; }

    public static String style(String text, String ansiCode) {
        if (text == null) {
            return "";
        }
        if (!COLOR_ENABLED || ansiCode == null || ansiCode.isEmpty()) {
            return text;
        }
        return ansiCode + text + RESET;
    }

    public static String title(String text) { return style(text, BRIGHT_CYAN); }
    public static String accent(String text) { return style(text, BRIGHT_YELLOW); }
    public static String border(String text) { return style(text, CYAN); }
    public static String muted(String text) { return style(text, MUTED); }
    public static String label(String text) { return style(text, CYAN); }
    public static String value(String text) { return style(text, BRIGHT_WHITE); }
    public static String success(String text) { return style(text, BRIGHT_GREEN); }
    public static String warning(String text) { return style(text, BRIGHT_YELLOW); }
    public static String danger(String text) { return style(text, BRIGHT_RED); }
    public static String info(String text) { return style(text, BRIGHT_BLUE); }
    public static String bold(String text) { return style(text, BOLD); }

    public static String repeat(String text, int count) {
        if (count <= 0 || text == null) {
            return "";
        }
        StringBuilder builder = new StringBuilder(text.length() * count);
        for (int i = 0; i < count; i++) {
            builder.append(text);
        }
        return builder.toString();
    }

    public static String padRight(String text, int width) {
        String safe = text == null ? "" : text;
        if (safe.length() >= width) {
            return safe;
        }
        return safe + repeat(" ", width - safe.length());
    }

    public static String padLeft(String text, int width) {
        String safe = text == null ? "" : text;
        if (safe.length() >= width) {
            return safe;
        }
        return repeat(" ", width - safe.length()) + safe;
    }

    public static String center(String text, int width) {
        String safe = text == null ? "" : text;
        if (safe.length() >= width) {
            return safe;
        }
        int totalPadding = width - safe.length();
        int left = totalPadding / 2;
        int right = totalPadding - left;
        return repeat(" ", left) + safe + repeat(" ", right);
    }

    public static String truncate(String text, int maxWidth) {
        String safe = text == null ? "" : text;
        if (maxWidth <= 0) {
            return "";
        }
        if (safe.length() <= maxWidth) {
            return safe;
        }
        if (maxWidth <= 3) {
            return safe.substring(0, maxWidth);
        }
        return safe.substring(0, maxWidth - 3) + "...";
    }

    /** Wraps text at word boundaries so each line fits within {@code maxWidth}. */
    public static List<String> wrapText(String text, int maxWidth) {
        List<String> lines = new ArrayList<>();
        if (text == null || text.trim().isEmpty()) {
            lines.add("");
            return lines;
        }
        int limit = Math.max(10, maxWidth);
        String[] paragraphs = text.trim().split("\\r?\\n");
        for (String paragraph : paragraphs) {
            String trimmed = paragraph.trim();
            if (trimmed.isEmpty()) {
                lines.add("");
                continue;
            }
            String[] words = trimmed.split("\\s+");
            StringBuilder current = new StringBuilder();
            for (String word : words) {
                if (word.length() > limit) {
                    if (current.length() > 0) {
                        lines.add(current.toString());
                        current.setLength(0);
                    }
                    int start = 0;
                    while (start < word.length()) {
                        int end = Math.min(start + limit, word.length());
                        lines.add(word.substring(start, end));
                        start = end;
                    }
                } else if (current.length() == 0) {
                    current.append(word);
                } else if (current.length() + 1 + word.length() <= limit) {
                    current.append(' ').append(word);
                } else {
                    lines.add(current.toString());
                    current.setLength(0);
                    current.append(word);
                }
            }
            if (current.length() > 0) {
                lines.add(current.toString());
            }
        }
        return lines;
    }

    /** Returns plain status indicator text for width-safe padding. */
    public static String statusPlainText(String status) {
        String normalized = hasText(status) ? status.trim() : "Pending";
        if ("In Service".equalsIgnoreCase(normalized)) {
            return bullet() + " In Service";
        }
        if ("Under Maintenance/Repair".equalsIgnoreCase(normalized)) {
            return warnMark() + " Under Maintenance/Repair";
        }
        if ("Out of Service".equalsIgnoreCase(normalized)) {
            return crossMark() + " Out of Service";
        }
        return openBullet() + " " + normalized;
    }

    /** Returns ANSI color code corresponding to an operational status. */
    public static String statusColorCode(String status) {
        if (!hasText(status)) {
            return MUTED;
        }
        String normalized = status.trim();
        if ("In Service".equalsIgnoreCase(normalized)) {
            return BRIGHT_GREEN;
        }
        if ("Under Maintenance/Repair".equalsIgnoreCase(normalized)) {
            return BRIGHT_YELLOW;
        }
        if ("Out of Service".equalsIgnoreCase(normalized)) {
            return BRIGHT_RED;
        }
        return MUTED;
    }

    public static String formatStatus(String status) {
        return style(statusPlainText(status), statusColorCode(status));
    }

    public static void printBanner(String titleText, String subtitleText, int innerWidth) {
        String line = repeat(dblHoriz(), innerWidth);
        System.out.println();
        System.out.println(border(dblTopLeft() + line + dblTopRight()));
        System.out.println(border(dblVert()) + title(center(titleText, innerWidth)) + border(dblVert()));
        if (hasText(subtitleText)) {
            System.out.println(border(dblVert()) + accent(center(subtitleText, innerWidth)) + border(dblVert()));
        }
        System.out.println(border(dblBotLeft() + line + dblBotRight()));
    }

    public static void printSectionHeader(String titleText, int innerWidth) {
        String line = repeat(horiz(), innerWidth);
        System.out.println();
        System.out.println(border(topLeft() + line + topRight()));
        System.out.println(border(vert()) + title(center(titleText, innerWidth)) + border(vert()));
        System.out.println(border(botLeft() + line + botRight()));
    }

    public static void printSuccess(String message) {
        System.out.println(success(checkMark() + " " + message));
    }

    public static void printError(String message) {
        System.out.println(danger(crossMark() + " " + message));
    }

    public static void printWarning(String message) {
        System.out.println(warning(warnMark() + " " + message));
    }

    public static void printInfo(String message) {
        System.out.println(info(infoMark() + " " + message));
    }

    public static String formatPrompt(String message) {
        String safe = message == null ? "" : message;
        String arrow = style(promptArrow() + " ", BRIGHT_CYAN);

        // Highlight trailing "(or 'back')" / "(DD/MM/YYYY, or 'back')" / "[default]" hints subtly.
        int parenIndex = safe.lastIndexOf('(');
        int bracketIndex = safe.lastIndexOf('[');
        int splitIndex = -1;
        if (parenIndex > 0) {
            splitIndex = parenIndex;
        } else if (bracketIndex > 0) {
            splitIndex = bracketIndex;
        }

        if (splitIndex > 0) {
            String mainPart = safe.substring(0, splitIndex);
            int colonIndex = safe.lastIndexOf(':');
            if (colonIndex > splitIndex) {
                String hintPart = safe.substring(splitIndex, colonIndex);
                String tail = safe.substring(colonIndex);
                return arrow + style(mainPart, BRIGHT_WHITE) + muted(hintPart) + style(tail, BRIGHT_WHITE);
            }
        }
        return arrow + style(safe, BRIGHT_WHITE);
    }

    public static String formatMenuItem(int number, String text) {
        String badge = style("[" + padLeft(String.valueOf(number), 2) + "]", BRIGHT_YELLOW);
        return badge + " " + style(text, BRIGHT_WHITE);
    }

    public static String formatBackOption(String text) {
        String badge = muted("[ 0]");
        return badge + " " + muted(text);
    }
}
