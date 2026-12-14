package com.ictuniversity.busmanagement.group2.console;

import com.ictuniversity.busmanagement.group2.service.BusService;
import com.ictuniversity.busmanagement.group2.service.DashboardService;
import com.ictuniversity.busmanagement.group2.service.DataImportService;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;
import java.util.Set;
import java.util.stream.Stream;

/** Interactive console wizard for discovering, previewing, and importing data files. */
public class ImportWizard {
    private static final int MENU_WIDTH = 70;
    private final BusService busService;
    private final DataImportService importService;
    private final DashboardService dashboardService = new DashboardService();

    /**
     * Creates an {@link ImportWizard} backed by the given services.
     *
     * @param busService service used to apply imported records
     * @param importService service used to parse import files
     */
    public ImportWizard(BusService busService, DataImportService importService) {
        this.busService = busService;
        this.importService = importService;
    }

    public boolean handleImport(Scanner input) {
        ConsoleTheme.clearScreen();
        ConsoleTheme.printSectionHeader("IMPORT DATA FROM FILE", MENU_WIDTH);
        ConsoleTheme.printInfo("Supported formats: JSON (.json), CSV (.csv), Excel XML (.xml)");

        List<Path> discovered = discoverImportFiles();
        if (!discovered.isEmpty()) {
            System.out.println();
            System.out.println(ConsoleTheme.label("  Detected files in workspace:"));
            for (int i = 0; i < discovered.size(); i++) {
                System.out.println("  " + ConsoleTheme.formatMenuItem(i + 1, discovered.get(i).toString()));
            }
            System.out.println("  " + ConsoleTheme.formatBackOption("Back"));
        }

        Path selectedPath;
        while (true) {
            String promptMsg = discovered.isEmpty()
                    ? "Enter path to file to import (or 'back'): "
                    : "Select [1-" + discovered.size() + "] or enter file path (or 'back'): ";
            System.out.print(ConsoleTheme.formatPrompt(promptMsg));
            String entry = input.nextLine().trim();
            if (ConsolePrompts.isBack(entry)) return false;
            if (entry.isEmpty()) {
                ConsoleTheme.printWarning("Please enter a file number or path, or type 'back'.");
                continue;
            }
            Integer fileIndex = InputValidator.parseInteger(entry);
            if (fileIndex != null && !discovered.isEmpty()) {
                if (fileIndex >= 1 && fileIndex <= discovered.size()) {
                    selectedPath = discovered.get(fileIndex - 1);
                    break;
                }
                ConsoleTheme.printError("Enter a number from 1 to " + discovered.size() + " or a valid path.");
                continue;
            }
            selectedPath = Paths.get(entry);
            break;
        }

        DataImportService.ImportPreview preview;
        try {
            preview = importService.parseFile(selectedPath);
        } catch (Exception exception) {
            ConsoleTheme.printError("Could not read import file: " + exception.getMessage());
            return true;
        }

        ConsoleTheme.clearScreen();
        ConsoleTheme.printSectionHeader("IMPORT PREVIEW", MENU_WIDTH);
        ConsoleFormatter.printImportPreview(preview);

        if (preview.isEmpty()) {
            ConsoleTheme.printWarning("No valid bus or maintenance records were found to import.");
            return true;
        }

        System.out.println();
        System.out.println(ConsoleTheme.label("  How should existing records be handled?"));
        System.out.println("  " + ConsoleTheme.formatMenuItem(1, "Merge (update matching buses with new values & add new)"));
        System.out.println("  " + ConsoleTheme.formatMenuItem(2, "Skip existing buses (only add new buses & records)"));
        System.out.println("  " + ConsoleTheme.formatMenuItem(3, "Replace all existing fleet & maintenance data"));
        System.out.println("  " + ConsoleTheme.formatBackOption("Cancel import"));

        Integer modeChoice = ConsolePrompts.readNumberInRangeOrBack(input, "Import mode (1-3): ", 1, 3);
        if (modeChoice == null) return false;

        DataImportService.ImportMode mode;
        switch (modeChoice) {
            case 1:
                mode = DataImportService.ImportMode.MERGE;
                break;
            case 2:
                mode = DataImportService.ImportMode.SKIP_EXISTING;
                break;
            case 3:
                if (!ConsolePrompts.confirm(input,
                        "Replace ALL current buses and maintenance records with this file?")) {
                    ConsoleTheme.printInfo("Import cancelled.");
                    return true;
                }
                mode = DataImportService.ImportMode.REPLACE;
                break;
            default:
                return false;
        }

        try {
            DataImportService.ImportSummary summary = busService.importData(preview, mode);
            System.out.println();
            ConsoleTheme.printSuccess(summary.formatSummary());
            ConsoleFormatter.printDashboard(dashboardService.summarize(busService.getAllBuses()));
        } catch (Exception exception) {
            ConsoleTheme.printError("Import failed: " + exception.getMessage());
        }
        return true;
    }

    private List<Path> discoverImportFiles() {
        List<Path> results = new ArrayList<>();
        String[] dirs = {".", "exports", "data"};
        for (String dirName : dirs) {
            Path dir = Paths.get(dirName);
            if (!Files.isDirectory(dir)) continue;
            try (Stream<Path> stream = Files.list(dir)) {
                stream.filter(Files::isRegularFile)
                        .filter(this::isSupportedImportFile)
                        .forEach(path -> {
                            Path clean = path.normalize();
                            if (!"buses.json".equalsIgnoreCase(clean.getFileName().toString())
                                    && !results.contains(clean)) {
                                results.add(clean);
                            }
                        });
            } catch (IOException ignored) {
                // Skip unreadable directories.
            }
        }
        Collections.sort(results, Comparator.comparing(Path::toString, String.CASE_INSENSITIVE_ORDER));
        return results.size() > 10 ? results.subList(0, 10) : results;
    }

    private boolean isSupportedImportFile(Path path) {
        String name = path.getFileName().toString().toLowerCase(Locale.ROOT);
        return name.endsWith(".json") || name.endsWith(".csv")
                || name.endsWith(".xml") || name.endsWith(".xls");
    }
}
