package com.ictuniversity.busmanagement.group2.console;

import java.io.InputStream;
import java.util.Scanner;

/** Owns the shared console input reader. */
public class ConsoleInputReader implements AutoCloseable {
    private final Scanner input;

    /** Creates a {@link ConsoleInputReader} reading from {@link System#in}. */
    public ConsoleInputReader() {
        this.input = new Scanner(System.in);
    }

    /**
     * Creates a {@link ConsoleInputReader} reading from the given input stream.
     *
     * @param inputStream input stream to wrap
     */
    public ConsoleInputReader(InputStream inputStream) {
        this.input = new Scanner(inputStream);
    }

    /** @return the underlying {@link Scanner} */
    public Scanner getScanner() {
        return input;
    }

    /** @return {@code true} if another line of input is available */
    public boolean hasNextLine() {
        return input.hasNextLine();
    }

    @Override
    public void close() {
        input.close();
    }
}
