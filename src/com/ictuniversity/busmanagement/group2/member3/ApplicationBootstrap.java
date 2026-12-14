package com.ictuniversity.busmanagement.group2.app;

import com.ictuniversity.busmanagement.group2.console.ConsoleInputReader;
import com.ictuniversity.busmanagement.group2.console.ConsoleMenu;
import com.ictuniversity.busmanagement.group2.service.BusService;

/**
 * Member 2 + Member 3 scaffold: application dependency setup and startup orchestration.
 * Intended to replace direct construction of shared objects in the legacy Main class.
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
