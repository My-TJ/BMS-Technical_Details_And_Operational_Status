package com.ictuniversity.busmanagement.group2.console;

import com.ictuniversity.busmanagement.group2.domain.Bus;
import com.ictuniversity.busmanagement.group2.domain.MaintenanceRecord;
import com.ictuniversity.busmanagement.group2.report.CsvExporter;
import com.ictuniversity.busmanagement.group2.report.ExcelXmlExporter;
import com.ictuniversity.busmanagement.group2.report.ReportService;
import com.ictuniversity.busmanagement.group2.service.BusService;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Scanner;
import java.util.Set;

/** Interactive console wizard for searching, filtering, selecting, and exporting records. */
public class ExportWizard {
    private static final int MENU_WIDTH = 74;
    private final BusService busService;

    /**
     * Creates an {@link ExportWizard} backed by the given {@link BusService}.
     *
     * @param busService service providing bus and maintenance queries
     */
    public ExportWizard(BusService busService) {
        this.busService = busService;
    }

    public boolean handleExport(Scanner input) {
        ConsoleTheme.clearScreen();
        ConsoleTheme.printSectionHeader("EXPORT DATA TO SPREADSHEET", MENU_WIDTH);
        System.out.println(ConsoleTheme.label("  How would you like to select records to export?"));
        System.out.println("  " + ConsoleTheme.formatMenuItem(1, "Search by keyword(s) across all fields"));
        System.out.println("  " + ConsoleTheme.formatMenuItem(2, "Filter by a specific field & sort"));
        System.out.println("  " + ConsoleTheme.formatMenuItem(3, "Browse all records and pick rows/columns"));
        System.out.println("  " + ConsoleTheme.formatBackOption("Back"));
        Integer modeChoice = ConsolePrompts.readNumberInRangeOrBack(input, "Selection mode (1-3): ", 1, 3);
        if (modeChoice == null) return false;

        if (modeChoice == 1) {
            String query = ConsolePrompts.promptNonEmpty(input,
                    "Enter search keyword(s) (or 'back'): ");
            if (query == null) return false;
            List<Bus> busMatches = busService.searchBuses(query);
            List<MaintenanceRecord> maintMatches = busService.searchMaintenance(query);
            if (busMatches.isEmpty() && maintMatches.isEmpty()) {
                ConsoleTheme.printWarning("No buses or maintenance records matched: " + query);
                return true;
            }
            exportDatasetsWizard(input, busMatches, maintMatches);
            return true;
        }

        if (modeChoice == 3) {
            exportDatasetsWizard(input, busService.getAllBuses(), busService.getAllMaintenanceRecords());
            return true;
        }

        // Mode 2: specific field filter + sort + row/column selection
        System.out.println();
        System.out.println(ConsoleTheme.label("  Choose what to export:"));
        System.out.println("  " + ConsoleTheme.formatMenuItem(1, "Buses"));
        System.out.println("  " + ConsoleTheme.formatMenuItem(2, "Maintenance records"));
        System.out.println("  " + ConsoleTheme.formatMenuItem(3, "Both datasets"));
        System.out.println("  " + ConsoleTheme.formatBackOption("Back"));
        Integer dataChoice = ConsolePrompts.readNumberInRangeOrBack(input, "Data choice (1-3): ", 1, 3);
        if (dataChoice == null) return false;

        Boolean excel = promptExportFormat(input);
        if (excel == null) return false;
        ReportService activeReportService = createReportService(excel);

        try {
            if (dataChoice == 1 || dataChoice == 3) {
                ConsoleTheme.clearScreen();
                ConsoleTheme.printSectionHeader("EXPORT BUSES", MENU_WIDTH);
                String[] filterFields = {"No filter", "Bus ID", "Make", "Model", "Year", "Fuel Type", "Operational Status"};
                String filterField = promptFilterField(input, filterFields, "Bus filter");
                if (filterField == null) return false;
                String filterValue = "";
                if (!"No filter".equals(filterField)) {
                    filterValue = ConsolePrompts.promptNonEmpty(input,
                            "Enter " + filterField + " text to match (or 'cancel'): ");
                    if (filterValue == null) return false;
                }

                String[] sortFields = {"Bus ID", "Make", "Model", "Year", "Fuel Type", "Operational Status", "Seating Capacity"};
                String sortField = promptChoiceByName(input, sortFields, "Sort buses by");
                if (sortField == null) return false;
                Boolean ascending = promptSortDirection(input);
                if (ascending == null) return false;

                List<Bus> buses = busService.filterAndSortBuses(
                        filterField, filterValue, sortField, ascending);
                exportBusSelection(input, buses, activeReportService, excel);
            }

            if (dataChoice == 2 || dataChoice == 3) {
                if (dataChoice == 2) {
                    ConsoleTheme.clearScreen();
                } else {
                    System.out.println();
                }
                ConsoleTheme.printSectionHeader("EXPORT MAINTENANCE RECORDS", MENU_WIDTH);
                String[] filterFields = {"No filter", "Bus ID", "Maintenance Date", "Maintenance Type", "Repair Description"};
                String filterField = promptFilterField(input, filterFields, "Maintenance filter");
                if (filterField == null) return false;
                String filterValue = "";
                if (!"No filter".equals(filterField)) {
                    filterValue = ConsolePrompts.promptNonEmpty(input,
                            "Enter " + filterField + " text to match (or 'cancel'): ");
                    if (filterValue == null) return false;
                }

                String[] sortFields = {"Maintenance Date", "Bus ID", "Maintenance Type", "Repair Description", "Downtime"};
                String sortField = promptChoiceByName(input, sortFields, "Sort maintenance records by");
                if (sortField == null) return false;
                Boolean ascending = promptSortDirection(input);
                if (ascending == null) return false;

                List<MaintenanceRecord> records = busService.filterAndSortMaintenance(
                        filterField, filterValue, sortField, ascending);
                exportMaintenanceSelection(input, records, activeReportService, excel);
            }
        } catch (Exception exception) {
            ConsoleTheme.printError("Export failed: " + exception.getMessage());
        }
        return true;
    }

    /** Shared export flow for pre-matched buses and/or maintenance records. */
    public void exportDatasetsWizard(Scanner input, List<Bus> buses, List<MaintenanceRecord> records) {
        boolean hasBuses = buses != null && !buses.isEmpty();
        boolean hasMaint = records != null && !records.isEmpty();
        if (!hasBuses && !hasMaint) {
            ConsoleTheme.printWarning("There are no records available to export.");
            return;
        }

        int dataChoice;
        if (hasBuses && hasMaint) {
            ConsoleTheme.clearScreen();
            ConsoleTheme.printSectionHeader("CHOOSE DATASET TO EXPORT", MENU_WIDTH);
            System.out.println("  " + ConsoleTheme.formatMenuItem(1, "Buses (" + buses.size() + " available)"));
            System.out.println("  " + ConsoleTheme.formatMenuItem(2, "Maintenance records (" + records.size() + " available)"));
            System.out.println("  " + ConsoleTheme.formatMenuItem(3, "Both datasets"));
            System.out.println("  " + ConsoleTheme.formatBackOption("Back"));
            Integer picked = ConsolePrompts.readNumberInRangeOrBack(input, "Data choice (1-3): ", 1, 3);
            if (picked == null) return;
            dataChoice = picked;
        } else {
            dataChoice = hasBuses ? 1 : 2;
        }

        Boolean excel = promptExportFormat(input);
        if (excel == null) return;
        ReportService activeReportService = createReportService(excel);

        try {
            if (dataChoice == 1 || dataChoice == 3) {
                ConsoleTheme.clearScreen();
                ConsoleTheme.printSectionHeader("EXPORT SELECTED BUSES", MENU_WIDTH);
                exportBusSelection(input, buses, activeReportService, excel);
            }
            if (dataChoice == 2 || dataChoice == 3) {
                if (dataChoice == 2) {
                    ConsoleTheme.clearScreen();
                } else {
                    System.out.println();
                }
                ConsoleTheme.printSectionHeader("EXPORT SELECTED MAINTENANCE", MENU_WIDTH);
                exportMaintenanceSelection(input, records, activeReportService, excel);
            }
        } catch (Exception exception) {
            ConsoleTheme.printError("Export failed: " + exception.getMessage());
        }
    }

    private void exportBusSelection(Scanner input, List<Bus> candidates,
                                    ReportService reportService, boolean excel) throws Exception {
        if (candidates == null || candidates.isEmpty()) {
            ConsoleTheme.printWarning("No buses match this selection. Nothing was exported.");
            return;
        }
        ConsoleFormatter.printNumberedBusTable(candidates);
        List<Bus> chosenBuses = selectSubset(input, candidates,
                "Select bus row numbers to export (e.g. 1,3 or 1-2; blank = all " + candidates.size() + "): ");
        if (chosenBuses == null) return;

        List<String> fields = promptBusFields(input);
        if (fields == null) return;
        String defaultName = excel ? "exports/buses.xml" : "exports/buses.csv";
        String fileName = ConsolePrompts.promptOptionalPath(input,
                "Bus filename [" + defaultName + "]: ", defaultName);
        if (fileName == null) return;
        Path destination = ensureSpreadsheetPath(fileName, excel);
        Path exported = reportService.exportBuses(chosenBuses, destination, fields);
        ConsoleTheme.printSuccess("Exported " + chosenBuses.size() + " bus(es) to: " + exported);
    }

    private void exportMaintenanceSelection(Scanner input, List<MaintenanceRecord> candidates,
                                            ReportService reportService, boolean excel) throws Exception {
        if (candidates == null || candidates.isEmpty()) {
            ConsoleTheme.printWarning("No maintenance records match this selection. Nothing was exported.");
            return;
        }
        ConsoleFormatter.printNumberedMaintenanceTable(candidates);
        List<MaintenanceRecord> chosenRecords = selectSubset(input, candidates,
                "Select maintenance row numbers to export (e.g. 1,3 or 1-2; blank = all " + candidates.size() + "): ");
        if (chosenRecords == null) return;

        List<String> fields = promptMaintenanceFields(input);
        if (fields == null) return;
        String defaultName = excel ? "exports/maintenance.xml" : "exports/maintenance.csv";
        String fileName = ConsolePrompts.promptOptionalPath(input,
                "Maintenance filename [" + defaultName + "]: ", defaultName);
        if (fileName == null) return;
        Path destination = ensureSpreadsheetPath(fileName, excel);
        Path exported = reportService.exportMaintenance(chosenRecords, destination, fields);
        ConsoleTheme.printSuccess("Exported " + chosenRecords.size() + " maintenance record(s) to: " + exported);
    }

    private Boolean promptExportFormat(Scanner input) {
        System.out.println();
        System.out.println(ConsoleTheme.label("  Choose output format:"));
        System.out.println("  " + ConsoleTheme.formatMenuItem(1, "CSV / spreadsheet"));
        System.out.println("  " + ConsoleTheme.formatMenuItem(2, "Excel-compatible XML spreadsheet"));
        System.out.println("  " + ConsoleTheme.formatBackOption("Back"));
        Integer formatChoice = ConsolePrompts.readNumberInRangeOrBack(input, "Format (1-2): ", 1, 2);
        return formatChoice == null ? null : (formatChoice == 2);
    }

    private ReportService createReportService(boolean excel) {
        return excel
                ? new ReportService(new ExcelXmlExporter())
                : new ReportService(new CsvExporter());
    }

    private <T> List<T> selectSubset(Scanner input, List<T> items, String promptMessage) {
        while (true) {
            System.out.print(ConsoleTheme.formatPrompt(promptMessage));
            String raw = input.nextLine().trim();
            if (ConsolePrompts.isBack(raw)) return null;
            List<Integer> indices = parseSelectionIndices(raw, items.size());
            if (!indices.isEmpty()) {
                List<T> selected = new ArrayList<>();
                for (Integer idx : indices) {
                    selected.add(items.get(idx));
                }
                return selected;
            }
            ConsoleTheme.printError("Enter numbers/ranges within 1-" + items.size()
                    + " (e.g. 1,3 or 1-2), blank for all, or 'back'.");
        }
    }

    /** Parses comma-separated 1-based numbers or ranges (e.g. "1, 3-5"); blank means all items. */
    private List<Integer> parseSelectionIndices(String raw, int size) {
        List<Integer> indices = new ArrayList<>();
        if (raw == null || raw.trim().isEmpty()) {
            for (int i = 0; i < size; i++) {
                indices.add(i);
            }
            return indices;
        }
        for (String part : raw.split(",")) {
            String token = part.trim();
            if (token.isEmpty()) continue;
            int dash = token.indexOf('-');
            if (dash > 0) {
                Integer start = InputValidator.parseInteger(token.substring(0, dash));
                Integer end = InputValidator.parseInteger(token.substring(dash + 1));
                if (start != null && end != null) {
                    int low = Math.max(1, Math.min(start, end));
                    int high = Math.min(size, Math.max(start, end));
                    for (int n = low; n <= high; n++) {
                        if (!indices.contains(n - 1)) indices.add(n - 1);
                    }
                }
            } else {
                Integer num = InputValidator.parseInteger(token);
                if (num != null && num >= 1 && num <= size && !indices.contains(num - 1)) {
                    indices.add(num - 1);
                }
            }
        }
        return indices;
    }

    private String promptFilterField(Scanner input, String[] fields, String label) {
        System.out.println(ConsoleTheme.label("  " + label + " (optional):"));
        for (int i = 0; i < fields.length; i++) {
            System.out.println("  " + ConsoleTheme.formatMenuItem(i + 1, fields[i]));
        }
        System.out.println("  " + ConsoleTheme.formatBackOption("Back"));
        Integer choice = ConsolePrompts.readNumberInRangeOrBack(input, "Filter choice: ", 1, fields.length);
        if (choice == null) return null;
        return fields[choice - 1];
    }

    private String promptChoiceByName(Scanner input, String[] fields, String label) {
        System.out.println(ConsoleTheme.label("  " + label + ":"));
        for (int i = 0; i < fields.length; i++) {
            System.out.println("  " + ConsoleTheme.formatMenuItem(i + 1, fields[i]));
        }
        System.out.println("  " + ConsoleTheme.formatBackOption("Back"));
        Integer choice = ConsolePrompts.readNumberInRangeOrBack(input, "Choice: ", 1, fields.length);
        if (choice == null) return null;
        return fields[choice - 1];
    }

    private Boolean promptSortDirection(Scanner input) {
        System.out.println(ConsoleTheme.label("  Sort direction:"));
        System.out.println("  " + ConsoleTheme.formatMenuItem(1, "Ascending"));
        System.out.println("  " + ConsoleTheme.formatMenuItem(2, "Descending"));
        System.out.println("  " + ConsoleTheme.formatBackOption("Back"));
        Integer choice = ConsolePrompts.readNumberInRangeOrBack(input, "Direction (1-2): ", 1, 2);
        if (choice == null) return null;
        return choice == 1;
    }

    private List<String> promptBusFields(Scanner input) {
        String[] fields = {
                "Bus ID", "Make", "Model", "Year", "Fuel Type", "Engine Details", "Engine Power",
                "Engine Torque", "Transmission", "Fuel Tank Capacity", "Fuel Consumption", "Seating Capacity",
                "Operational Status", "Reason", "Information Source", "Verification Date"
        };
        System.out.println(ConsoleTheme.label("  Available bus fields:"));
        for (int i = 0; i < fields.length; i++) {
            System.out.println("  " + ConsoleTheme.formatMenuItem(i + 1, fields[i]));
        }
        return promptSelectedFields(input, fields,
                "Enter field numbers/ranges (e.g. 1,3 or 1-4; blank = all, or 'back'): ");
    }

    private List<String> promptMaintenanceFields(Scanner input) {
        String[] fields = {
                "Bus ID", "Maintenance Date", "Maintenance Type", "Repair Description",
                "Parts Replaced", "Downtime", "Information Source"
        };
        System.out.println(ConsoleTheme.label("  Available maintenance fields:"));
        for (int i = 0; i < fields.length; i++) {
            System.out.println("  " + ConsoleTheme.formatMenuItem(i + 1, fields[i]));
        }
        return promptSelectedFields(input, fields,
                "Enter field numbers/ranges (e.g. 1,3 or 1-4; blank = all, or 'back'): ");
    }

    private List<String> promptSelectedFields(Scanner input, String[] fields, String message) {
        while (true) {
            System.out.print(ConsoleTheme.formatPrompt(message));
            String value = input.nextLine().trim();
            if (ConsolePrompts.isBack(value)) return null;
            List<Integer> indices = parseSelectionIndices(value, fields.length);
            if (!indices.isEmpty()) {
                List<String> selected = new ArrayList<>();
                for (Integer idx : indices) {
                    selected.add(fields[idx]);
                }
                return selected;
            }
            ConsoleTheme.printError("Enter numbers/ranges within 1-" + fields.length + ", blank for all, or 'back'.");
        }
    }

    private Path ensureSpreadsheetPath(String fileName, boolean excel) {
        Path destination = Paths.get(fileName.trim());
        String lower = destination.toString().toLowerCase();
        if (excel && !lower.endsWith(".xml") && !lower.endsWith(".xls")) {
            destination = destination.resolveSibling(destination.getFileName() + ".xml");
        } else if (!excel && !lower.endsWith(".csv")) {
            destination = destination.resolveSibling(destination.getFileName() + ".csv");
        }
        if (!destination.isAbsolute() && destination.getParent() == null) {
            destination = Paths.get("exports", destination.toString());
        }
        return destination;
    }

    private String emptyToNull(String value) {
        return value == null || value.trim().isEmpty() ? null : value.trim();
    }
}
