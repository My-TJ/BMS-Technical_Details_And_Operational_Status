package com.ictuniversity.busmanagement.group2.console;

import java.util.Scanner;

/**
 * Member 3 scaffold: cancellation, repeat-prompt, and Scanner lifecycle behavior.
 */
public class ConsoleInputReader implements AutoCloseable {
    private final Scanner input;

    public ConsoleInputReader() {
        this.input = new Scanner(System.in);
    }

    public Scanner getScanner() {
        return input;
    }

    @Override
    public void close() {
        input.close();
    }
}
