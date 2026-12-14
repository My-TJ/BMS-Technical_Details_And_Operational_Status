package com.ictuniversity.busmanagement.group2.console;

import com.ictuniversity.busmanagement.group2.domain.Bus;
import com.ictuniversity.busmanagement.group2.domain.MaintenanceRecord;
import com.ictuniversity.busmanagement.group2.service.BusService;
import com.ictuniversity.busmanagement.group2.service.DashboardService;
import com.ictuniversity.busmanagement.group2.service.MaintenanceService;
import com.ictuniversity.busmanagement.group2.service.OperationResult;
import com.ictuniversity.busmanagement.group2.service.OperationalStatusService;
import com.ictuniversity.busmanagement.group2.report.ReportService;
import com.ictuniversity.busmanagement.group2.report.CsvExporter;
import com.ictuniversity.busmanagement.group2.report.ExcelXmlExporter;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/** Displays and dispatches the Group 2 console menu. */
public class ConsoleMenu {
    private static final int MENU_WIDTH = 70;

    private final BusService busService;
    private final MaintenanceService maintenanceService;
    private final OperationalStatusService statusService;
    private final DashboardService dashboardService;
    private final ReportService reportService;

    public ConsoleMenu(BusService busService) {
        this.busService = busService;
        this.maintenanceService = new MaintenanceService();
        this.statusService = new OperationalStatusService();
        this.dashboardService = new DashboardService();
        this.reportService = new ReportService();
    }

    public void run(Scanner input) {
        busService.loadPreloadedBuses();
        boolean running = true;

        while (running) {
            printMenu();
            int choice = ConsolePrompts.readNumberInRange(input, "Enter your choice (1-12): ", 1, 12);

            switch (choice) {
                case 1:
                    handleAddBus(input);
                    break;
                case 2:
                    ConsoleTheme.printSectionHeader("VIEW BUS TECHNICAL DETAILS", MENU_WIDTH);
                    System.out.print(ConsoleTheme.formatPrompt("Enter bus identification (or 'back'): "));
                    String busId = input.nextLine().trim();
                    if (!ConsolePrompts.isBack(busId)) printBus(busId);
                    break;
                case 3:
                    searchBuses(input);
                    break;
                case 4:
                    handleUpdateTechnicalDetails(input);
                    break;
                case 5:
                    handleUpdateStatus(input);
                    break;
                case 6:
                    handleRecordMaintenance(input);
                    break;
                case 7:
                    ConsoleTheme.printSectionHeader("VIEW MAINTENANCE HISTORY", MENU_WIDTH);
                    System.out.print(ConsoleTheme.formatPrompt("Enter bus identification (or 'back'): "));
                    busId = input.nextLine().trim();
                    if (!ConsolePrompts.isBack(busId)) viewMaintenanceHistory(busId);
                    break;
                case 8:
                    viewAllBuses();
                    break;
                case 9:
                    viewAllMaintenanceRecords();
                    break;
                case 10:
                    ConsoleFormatter.printDashboard(dashboardService.summarize(busService.getAllBuses()));
                    break;
                case 11:
                    handleExport(input);
                    break;
                case 12:
                    System.out.println();
                    ConsoleTheme.printInfo("Exiting Group 2 System. Goodbye!");
                    running = false;
                    break;
                default:
                    ConsoleTheme.printError("Invalid choice. Please enter a number from 1 to 12.");
            }
        }
    }

    private void printMenu() {
        List<Bus> allBuses = busService.getAllBuses();
        ConsoleTheme.printBanner(
                "ICT UNIVERSITY  " + ConsoleTheme.bullet() + "  BUS MANAGEMENT SYSTEM",
                "Group 2: Technical Details & Operational Status",
                MENU_WIDTH);
        ConsoleFormatter.printMiniSummary(dashboardService.summarize(allBuses), allBuses.size());

        String top = ConsoleTheme.topLeft() + ConsoleTheme.repeat(ConsoleTheme.horiz(), MENU_WIDTH)
                + ConsoleTheme.topRight();
        String mid = ConsoleTheme.teeRight() + ConsoleTheme.repeat(ConsoleTheme.horiz(), MENU_WIDTH)
                + ConsoleTheme.teeLeft();
        String bot = ConsoleTheme.botLeft() + ConsoleTheme.repeat(ConsoleTheme.horiz(), MENU_WIDTH)
                + ConsoleTheme.botRight();

        System.out.println(ConsoleTheme.border(top));
        printMenuGroupHeader("FLEET & TECHNICAL DETAILS");
        printMenuRow(1, "Add Bus Technical Details");
        printMenuRow(2, "View Bus Technical Details");
        printMenuRow(3, "Search for a Bus");
        printMenuRow(4, "Update Bus Technical Details");

        System.out.println(ConsoleTheme.border(mid));
        printMenuGroupHeader("OPERATIONS & MAINTENANCE");
        printMenuRow(5, "Update Operational Status");
        printMenuRow(6, "Record Maintenance / Repairs");
        printMenuRow(7, "View Maintenance History");

        System.out.println(ConsoleTheme.border(mid));
        printMenuGroupHeader("REPORTS & ANALYTICS");
        printMenuRow(8, "View All Buses");
        printMenuRow(9, "View All Maintenance Records");
        printMenuRow(10, "View Status Dashboard");
        printMenuRow(11, "Export Data to Spreadsheet");

        System.out.println(ConsoleTheme.border(mid));
        printExitRow(12, "Exit Application");
        System.out.println(ConsoleTheme.border(bot));
        System.out.println(ConsoleTheme.muted("  Tip: Type 'back', 'cancel', or '0' inside any flow to return."));
    }

    private void printMenuGroupHeader(String groupTitle) {
        String padded = ConsoleTheme.padRight("  " + groupTitle, MENU_WIDTH);
        System.out.println(ConsoleTheme.border(ConsoleTheme.vert())
                + ConsoleTheme.label(padded)
                + ConsoleTheme.border(ConsoleTheme.vert()));
    }

    private void printMenuRow(int number, String labelText) {
        String plain = "  [" + ConsoleTheme.padLeft(String.valueOf(number), 2) + "] " + labelText;
        int trailing = Math.max(0, MENU_WIDTH - plain.length());
        System.out.println(
                ConsoleTheme.border(ConsoleTheme.vert())
                + "  "
                + ConsoleTheme.formatMenuItem(number, labelText)
                + ConsoleTheme.repeat(" ", trailing)
                + ConsoleTheme.border(ConsoleTheme.vert()));
    }

    private void printExitRow(int number, String labelText) {
        String plain = "  [" + ConsoleTheme.padLeft(String.valueOf(number), 2) + "] " + labelText;
        int trailing = Math.max(0, MENU_WIDTH - plain.length());
        System.out.println(
                ConsoleTheme.border(ConsoleTheme.vert())
                + "  "
                + ConsoleTheme.style("[" + ConsoleTheme.padLeft(String.valueOf(number), 2) + "]", ConsoleTheme.BRIGHT_RED)
                + " "
                + ConsoleTheme.style(labelText, ConsoleTheme.BRIGHT_WHITE)
                + ConsoleTheme.repeat(" ", trailing)
                + ConsoleTheme.border(ConsoleTheme.vert()));
    }

    private void printBus(String busId) {
        Bus bus = busService.findBus(busId);
        if (bus == null) {
            ConsoleTheme.printWarning("No record found for bus ID: " + busId);
        } else {
            ConsoleFormatter.printBus(bus);
        }
    }

    private void handleAddBus(Scanner input) {
        ConsoleTheme.printSectionHeader("ADD BUS TECHNICAL DETAILS", MENU_WIDTH);
        String busId = ConsolePrompts.promptNonEmpty(input, "Enter bus identification (or 'back'): ");
        if (busId == null) return;

        Bus bus = new Bus(busId);
        String fuelType = ConsolePrompts.promptNonEmpty(input, "Enter fuel type (or 'back'): ");
        if (fuelType == null) return;
        String engineDetails = ConsolePrompts.promptNonEmpty(input, "Enter engine details (or 'back'): ");
        if (engineDetails == null) return;
        String enginePower = ConsolePrompts.promptNonEmpty(input, "Enter engine power (or 'back'): ");
        if (enginePower == null) return;
        String fuelConsumption = ConsolePrompts.promptNonEmpty(input, "Enter fuel consumption (or 'back'): ");
        if (fuelConsumption == null) return;
        String source = ConsolePrompts.promptNonEmpty(input, "Enter information source (or 'back'): ");
        if (source == null) return;
        String date = ConsolePrompts.promptDate(input, "Enter verification date (DD/MM/YYYY, or 'back'): ");
        if (date == null) return;

        bus.setFuelType(fuelType);
        bus.setEngineDetails(engineDetails);
        bus.setEnginePower(enginePower);
        bus.setFuelConsumption(fuelConsumption);
        bus.setInformationSource(source);
        bus.setVerificationDate(date);

        printResult(busService.addBus(bus));
    }

    private void handleUpdateTechnicalDetails(Scanner input) {
        ConsoleTheme.printSectionHeader("UPDATE BUS TECHNICAL DETAILS", MENU_WIDTH);
        String busId = ConsolePrompts.promptNonEmpty(input, "Enter bus identification (or 'back'): ");
        if (busId == null) return;

        if (busService.findBus(busId) == null) {
            ConsoleTheme.printWarning("No record found for bus ID: " + busId);
            return;
        }

        String fuelType = ConsolePrompts.promptNonEmpty(input, "Enter fuel type (or 'back'): ");
        if (fuelType == null) return;
        String engineDetails = ConsolePrompts.promptNonEmpty(input, "Enter engine details (or 'back'): ");
        if (engineDetails == null) return;
        String enginePower = ConsolePrompts.promptNonEmpty(input, "Enter engine power (or 'back'): ");
        if (enginePower == null) return;
        String fuelConsumption = ConsolePrompts.promptNonEmpty(input, "Enter fuel consumption (or 'back'): ");
        if (fuelConsumption == null) return;
        String source = ConsolePrompts.promptNonEmpty(input, "Enter information source (or 'back'): ");
        if (source == null) return;
        String date = ConsolePrompts.promptDate(input, "Enter verification date (DD/MM/YYYY, or 'back'): ");
        if (date == null) return;

        printResult(busService.updateTechnicalDetails(busId, fuelType, engineDetails,
                enginePower, fuelConsumption, source, date));
    }

    private void handleUpdateStatus(Scanner input) {
        ConsoleTheme.printSectionHeader("UPDATE OPERATIONAL STATUS", MENU_WIDTH);
        String busId = ConsolePrompts.promptNonEmpty(input, "Enter bus identification (or 'back'): ");
        if (busId == null) return;

        Bus existing = busService.findBus(busId);
        if (existing == null) {
            ConsoleTheme.printWarning("No record found for bus ID: " + busId);
            return;
        }

        System.out.println();
        System.out.println("  Current status: " + ConsoleTheme.formatStatus(existing.getOperationalStatus()));
        System.out.println("  " + ConsoleTheme.formatMenuItem(1, ConsoleTheme.formatStatus("In Service")));
        System.out.println("  " + ConsoleTheme.formatMenuItem(2, ConsoleTheme.formatStatus("Out of Service")));
        System.out.println("  " + ConsoleTheme.formatMenuItem(3, ConsoleTheme.formatStatus("Under Maintenance/Repair")));
        System.out.println("  " + ConsoleTheme.formatBackOption("Back"));

        Integer statusChoice = ConsolePrompts.readNumberInRangeOrBack(input,
                "Enter your choice (1-3): ", 1, 3);
        if (statusChoice == null) return;

        String status;
        String reason = "";
        switch (statusChoice) {
            case 1:
                status = "In Service";
                break;
            case 2:
                status = "Out of Service";
                reason = ConsolePrompts.promptNonEmpty(input, "Enter verified reason for unavailability (or 'back'): ");
                if (reason == null) return;
                break;
            case 3:
                status = "Under Maintenance/Repair";
                reason = ConsolePrompts.promptNonEmpty(input, "Enter verified reason for unavailability (or 'back'): ");
                if (reason == null) return;
                break;
            default:
                throw new IllegalStateException("Status choice was not validated.");
        }

        OperationResult validation = statusService.validate(status, reason);
        if (!validation.isSuccessful()) {
            printResult(validation);
            return;
        }

        String source = ConsolePrompts.promptNonEmpty(input, "Enter information source (or 'back'): ");
        if (source == null) return;
        String date = ConsolePrompts.promptDate(input, "Enter verification date (DD/MM/YYYY, or 'back'): ");
        if (date == null) return;
        printResult(busService.updateOperationalStatus(busId,
                statusService.normalizeStatus(status), reason, source, date));
    }

    private void handleRecordMaintenance(Scanner input) {
        ConsoleTheme.printSectionHeader("RECORD MAINTENANCE / REPAIRS", MENU_WIDTH);
        String busId = ConsolePrompts.promptNonEmpty(input, "Enter bus identification (or 'back'): ");
        if (busId == null) return;

        if (busService.findBus(busId) == null) {
            ConsoleTheme.printWarning("No record found for bus ID: " + busId + " — add its technical details first.");
            return;
        }

        String date = ConsolePrompts.promptDate(input, "Enter maintenance date (DD/MM/YYYY, or 'back'): ");
        if (date == null) return;
        String type = ConsolePrompts.promptNonEmpty(input, "Enter maintenance type (or 'back'): ");
        if (type == null) return;
        String description = ConsolePrompts.promptNonEmpty(input, "Enter repair description (or 'back'): ");
        if (description == null) return;
        String parts = ConsolePrompts.promptNonEmpty(input, "Enter parts replaced (or 'back'): ");
        if (parts == null) return;
        String downtime = ConsolePrompts.promptNonEmpty(input, "Enter downtime (or 'back'): ");
        if (downtime == null) return;
        String source = ConsolePrompts.promptNonEmpty(input, "Enter information source (or 'back'): ");
        if (source == null) return;

        MaintenanceRecord record = new MaintenanceRecord(busId, date, type,
                description, parts, downtime, source);
        OperationResult validation = maintenanceService.validateForOperation(record);
        if (!validation.isSuccessful()) {
            printResult(validation);
            return;
        }
        printResult(busService.recordMaintenance(record));
    }

    private void viewMaintenanceHistory(String busId) {
        if (busService.findBus(busId) == null) {
            ConsoleTheme.printWarning("No record found for bus ID: " + busId);
            return;
        }
        List<MaintenanceRecord> history = busService.getMaintenanceHistory(busId);
        if (history.isEmpty()) {
            ConsoleTheme.printInfo("No maintenance records found for bus ID: " + busId);
            return;
        }
        ConsoleTheme.printInfo("Found " + history.size() + " maintenance record(s) for " + busId);
        for (MaintenanceRecord record : history) {
            ConsoleFormatter.printMaintenanceRecord(record);
        }
    }

    private void viewAllBuses() {
        ConsoleTheme.printSectionHeader("ALL FLEET BUSES", MENU_WIDTH);
        ConsoleFormatter.printBusTable(busService.getAllBuses());
        ConsoleFormatter.printDashboard(dashboardService.summarize(busService.getAllBuses()));
    }

    private void viewAllMaintenanceRecords() {
        ConsoleTheme.printSectionHeader("ALL MAINTENANCE RECORDS", MENU_WIDTH);
        List<MaintenanceRecord> records = busService.getAllMaintenanceRecords();
        if (records.isEmpty()) {
            ConsoleTheme.printInfo("No maintenance records have been recorded yet.");
            return;
        }
        ConsoleTheme.printInfo("Total maintenance records: " + records.size());
        for (MaintenanceRecord record : records) {
            ConsoleFormatter.printMaintenanceRecord(record);
        }
    }

    private void printResult(OperationResult result) {
        if (result.isSuccessful()) {
            ConsoleTheme.printSuccess(result.getMessage());
        } else {
            ConsoleTheme.printError(result.getMessage());
        }
    }

    private void searchBuses(Scanner input) {
        ConsoleTheme.printSectionHeader("SEARCH BUSES", MENU_WIDTH);
        System.out.print(ConsoleTheme.formatPrompt("Search by ID, make, model, status, or fuel type (or 'back'): "));
        String query = input.nextLine().trim();
        if (ConsolePrompts.isBack(query)) return;

        List<Bus> matches = busService.searchBuses(query);
        if (matches.isEmpty()) {
            ConsoleTheme.printWarning("No buses matched: " + query);
            return;
        }
        ConsoleTheme.printSuccess("Found " + matches.size() + " matching bus(es).");
        ConsoleFormatter.printBusTable(matches);
    }

    private void handleExport(Scanner input) {
        ConsoleTheme.printSectionHeader("EXPORT DATA TO SPREADSHEET", MENU_WIDTH);
        System.out.println(ConsoleTheme.label("  Choose what to export:"));
        System.out.println("  " + ConsoleTheme.formatMenuItem(1, "Buses"));
        System.out.println("  " + ConsoleTheme.formatMenuItem(2, "Maintenance records"));
        System.out.println("  " + ConsoleTheme.formatMenuItem(3, "Both datasets"));
        System.out.println("  " + ConsoleTheme.formatBackOption("Back"));
        Integer dataChoice = ConsolePrompts.readNumberInRangeOrBack(input, "Data choice (1-3): ", 1, 3);
        if (dataChoice == null) return;

        System.out.println();
        System.out.println(ConsoleTheme.label("  Choose output format:"));
        System.out.println("  " + ConsoleTheme.formatMenuItem(1, "CSV / spreadsheet"));
        System.out.println("  " + ConsoleTheme.formatMenuItem(2, "Excel-compatible XML spreadsheet"));
        System.out.println("  " + ConsoleTheme.formatBackOption("Back"));
        Integer formatChoice = ConsolePrompts.readNumberInRangeOrBack(input, "Format (1-2): ", 1, 2);
        if (formatChoice == null) return;

        boolean excel = formatChoice == 2;

        ReportService activeReportService = excel
                ? new ReportService(new ExcelXmlExporter())
                : new ReportService(new CsvExporter());

        try {
            if (dataChoice == 1 || dataChoice == 3) {
                System.out.println();
                ConsoleTheme.printInfo("Configure the bus export:");
                String[] filterFields = {"No filter", "Bus ID", "Make", "Model", "Year", "Fuel Type", "Operational Status"};
                String filterField = promptFilterField(input, filterFields, "Bus filter");
                if (filterField == null) return;
                String filterValue = "";
                if (!"No filter".equals(filterField)) {
                    filterValue = ConsolePrompts.promptNonEmpty(input,
                            "Enter " + filterField + " text to match (or 'cancel'): ");
                    if (filterValue == null) return;
                }

                String[] sortFields = {"Bus ID", "Make", "Model", "Year", "Fuel Type", "Operational Status", "Seating Capacity"};
                String sortField = promptChoiceByName(input, sortFields, "Sort buses by");
                if (sortField == null) return;
                Boolean ascending = promptSortDirection(input);
                if (ascending == null) return;

                List<Bus> buses = busService.filterAndSortBuses(
                        filterField, filterValue, sortField, ascending);
                if (buses.isEmpty()) {
                    ConsoleTheme.printWarning("No buses match this filter. Nothing was exported.");
                } else {
                    List<String> fields = promptBusFields(input);
                    if (fields == null) return;
                    String defaultName = excel ? "exports/buses.xml" : "exports/buses.csv";
                    String fileName = ConsolePrompts.promptOptionalPath(input,
                            "Bus filename [" + defaultName + "]: ", defaultName);
                    if (fileName == null) return;
                    Path destination = ensureSpreadsheetPath(fileName, excel);
                    Path exported = activeReportService.exportBuses(buses, destination, fields);
                    ConsoleTheme.printSuccess("Exported " + buses.size() + " buses to: " + exported);
                }
            }

            if (dataChoice == 2 || dataChoice == 3) {
                System.out.println();
                ConsoleTheme.printInfo("Configure the maintenance export:");
                String[] filterFields = {"No filter", "Bus ID", "Maintenance Date", "Maintenance Type", "Repair Description"};
                String filterField = promptFilterField(input, filterFields, "Maintenance filter");
                if (filterField == null) return;
                String filterValue = "";
                if (!"No filter".equals(filterField)) {
                    filterValue = ConsolePrompts.promptNonEmpty(input,
                            "Enter " + filterField + " text to match (or 'cancel'): ");
                    if (filterValue == null) return;
                }

                String[] sortFields = {"Maintenance Date", "Bus ID", "Maintenance Type", "Repair Description", "Downtime"};
                String sortField = promptChoiceByName(input, sortFields, "Sort maintenance records by");
                if (sortField == null) return;
                Boolean ascending = promptSortDirection(input);
                if (ascending == null) return;

                List<MaintenanceRecord> records = busService.filterAndSortMaintenance(
                        filterField, filterValue, sortField, ascending);
                if (records.isEmpty()) {
                    ConsoleTheme.printWarning("No maintenance records match this filter. Nothing was exported.");
                } else {
                    List<String> fields = promptMaintenanceFields(input);
                    if (fields == null) return;
                    String defaultName = excel ? "exports/maintenance.xml" : "exports/maintenance.csv";
                    String fileName = ConsolePrompts.promptOptionalPath(input,
                            "Maintenance filename [" + defaultName + "]: ", defaultName);
                    if (fileName == null) return;
                    Path destination = ensureSpreadsheetPath(fileName, excel);
                    Path exported = activeReportService.exportMaintenance(records, destination, fields);
                    ConsoleTheme.printSuccess("Exported " + records.size() + " maintenance records to: " + exported);
                }
            }
        } catch (Exception exception) {
            ConsoleTheme.printError("Export failed: " + exception.getMessage());
        }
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
                "Enter field numbers separated by commas (blank = all): ");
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
                "Enter field numbers separated by commas (blank = all): ");
    }

    private List<String> promptSelectedFields(Scanner input, String[] fields, String message) {
        System.out.print(ConsoleTheme.formatPrompt(message));
        String value = input.nextLine().trim();
        if (value.isEmpty()) return java.util.Arrays.asList(fields);

        List<String> selected = new ArrayList<>();
        for (String part : value.split(",")) {
            Integer number = InputValidator.parseInteger(part);
            if (number != null && number >= 1 && number <= fields.length
                    && !selected.contains(fields[number - 1])) {
                selected.add(fields[number - 1]);
            }
        }
        return selected.isEmpty() ? java.util.Arrays.asList(fields) : selected;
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
}
