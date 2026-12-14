package com.ictuniversity.busmanagement.group2.console;

import java.io.InputStream;
import java.util.Scanner;

/** Owns the shared console input reader. */
public class ConsoleInputReader implements AutoCloseable {
    private final Scanner input;

    public ConsoleInputReader() {
        this.input = new Scanner(System.in);
    }

    public ConsoleInputReader(InputStream inputStream) {
        this.input = new Scanner(inputStream);
    }

    public Scanner getScanner() {
        return input;
    }

    public boolean hasNextLine() {
        return input.hasNextLine();
    }

    @Override
    public void close() {
        input.close();
    }
}
