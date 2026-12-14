package com.ictuniversity.busmanagement.group2.app;

import com.ictuniversity.busmanagement.group2.console.ConsoleInputReader;
import com.ictuniversity.busmanagement.group2.console.ConsoleMenu;
import com.ictuniversity.busmanagement.group2.service.BusService;

/**
 * Creates Member 1, Member 2, and Member 3 dependencies and starts the application.
 */
public class ApplicationBootstrap {
    /** Creates application dependencies and starts the console application. */
    public static void start() {
        BusService busService = new BusService();
        ConsoleMenu consoleMenu = new ConsoleMenu(busService);

        try (ConsoleInputReader reader = new ConsoleInputReader()) {
            consoleMenu.run(reader.getScanner());
        }
    }
}
