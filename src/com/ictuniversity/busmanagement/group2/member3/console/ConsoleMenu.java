package com.ictuniversity.busmanagement.group2.console;

import com.ictuniversity.busmanagement.group2.domain.Bus;
import com.ictuniversity.busmanagement.group2.domain.MaintenanceRecord;
import com.ictuniversity.busmanagement.group2.report.CsvExporter;
import com.ictuniversity.busmanagement.group2.report.ExcelXmlExporter;
import com.ictuniversity.busmanagement.group2.report.ReportService;
import com.ictuniversity.busmanagement.group2.service.BusService;
import com.ictuniversity.busmanagement.group2.service.DashboardService;
import com.ictuniversity.busmanagement.group2.service.DataImportService;
import com.ictuniversity.busmanagement.group2.service.MaintenanceService;
import com.ictuniversity.busmanagement.group2.service.OperationResult;
import com.ictuniversity.busmanagement.group2.service.OperationalStatusService;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;
import java.util.stream.Stream;

/** Displays and dispatches the Group 2 console menu. */
public class ConsoleMenu {
    private static final int MENU_WIDTH = 70;

    private final BusService busService;
    private final MaintenanceService maintenanceService;
    private final OperationalStatusService statusService;
    private final DashboardService dashboardService;
    private final DataImportService importService;

    /**
     * Creates a {@link ConsoleMenu} backed by the given {@link BusService}.
     *
     * @param busService service used for bus and maintenance operations
     */
    public ConsoleMenu(BusService busService) {
        this.busService = busService;
        this.maintenanceService = new MaintenanceService();
        this.statusService = new OperationalStatusService();
        this.dashboardService = new DashboardService();
        this.importService = new DataImportService();
    }

    /**
     * Runs the interactive main menu loop until the user chooses to exit.
     *
     * @param input scanner reading user input
     */
    public void run(Scanner input) {
        busService.loadPreloadedBuses();
        boolean running = true;

        while (running) {
            ConsoleTheme.clearScreen();
            printMenu();
            int choice = ConsolePrompts.readNumberInRange(input, "Enter your choice (1-13): ", 1, 13);

            boolean pauseAfter = false;
            switch (choice) {
                case 1:
                    pauseAfter = handleAddBus(input);
                    break;
                case 2:
                    pauseAfter = handleViewBus(input);
                    break;
                case 3:
                    pauseAfter = searchBuses(input);
                    break;
                case 4:
                    pauseAfter = handleUpdateTechnicalDetails(input);
                    break;
                case 5:
                    pauseAfter = handleUpdateStatus(input);
                    break;
                case 6:
                    pauseAfter = handleRecordMaintenance(input);
                    break;
                case 7:
                    pauseAfter = handleViewMaintenanceHistory(input);
                    break;
                case 8:
                    pauseAfter = viewAllBuses(input);
                    break;
                case 9:
                    pauseAfter = viewAllMaintenanceRecords(input);
                    break;
                case 10:
                    ConsoleTheme.clearScreen();
                    ConsoleFormatter.printDashboard(dashboardService.summarize(busService.getAllBuses()));
                    pauseAfter = true;
                    break;
                case 11:
                    pauseAfter = handleImport(input);
                    break;
                case 12:
                    pauseAfter = handleExport(input);
                    break;
                case 13:
                    ConsoleTheme.clearScreen();
                    ConsoleTheme.printInfo("Exiting Group 2 System. Goodbye!");
                    running = false;
                    break;
                default:
                    ConsoleTheme.printError("Invalid choice. Please enter a number from 1 to 13.");
                    pauseAfter = true;
            }

            if (running && pauseAfter) {
                ConsolePrompts.pauseForEnter(input);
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
        printMenuRow(3, "Search Buses & Maintenance (Inspect / Export)");
        printMenuRow(4, "Update Bus Technical Details");

        System.out.println(ConsoleTheme.border(mid));
        printMenuGroupHeader("OPERATIONS & MAINTENANCE");
        printMenuRow(5, "Update Operational Status");
        printMenuRow(6, "Record Maintenance / Repairs");
        printMenuRow(7, "View Maintenance History");

        System.out.println(ConsoleTheme.border(mid));
        printMenuGroupHeader("DATA, REPORTS & ANALYTICS");
        printMenuRow(8, "View All Buses");
        printMenuRow(9, "View All Maintenance Records");
        printMenuRow(10, "View Status Dashboard");
        printMenuRow(11, "Import Data from File (JSON / CSV / Excel XML)");
        printMenuRow(12, "Export Data to Spreadsheet");

        System.out.println(ConsoleTheme.border(mid));
        printExitRow(13, "Exit Application");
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

    /** Lets the user select a bus by number, Bus ID, or partial search text. */
    private Bus selectBus(Scanner input, String headerTitle) {
        ConsoleTheme.clearScreen();
        ConsoleTheme.printSectionHeader(headerTitle, MENU_WIDTH);
        List<Bus> buses = busService.getAllBuses();
        if (buses.isEmpty()) {
            ConsoleTheme.printWarning("No buses are registered yet. Add a bus or import a file first.");
            ConsolePrompts.pauseForEnter(input);
            return null;
        }

        ConsoleFormatter.printBusPickerList(buses);
        while (true) {
            System.out.print(ConsoleTheme.formatPrompt(
                    "Select bus [1-" + buses.size() + "] or enter Bus ID/keyword (or 'back'): "));
            String text = input.nextLine().trim();
            if (ConsolePrompts.isBack(text)) {
                return null;
            }
            Integer index = InputValidator.parseInteger(text);
            if (index != null) {
                if (index >= 1 && index <= buses.size()) {
                    return buses.get(index - 1);
                }
                ConsoleTheme.printError("Please enter a number from 1 to " + buses.size() + ", or a Bus ID.");
                continue;
            }
            Bus exact = busService.findBus(text);
            if (exact != null) {
                return exact;
            }
            List<Bus> matches = busService.searchBuses(text);
            if (matches.size() == 1) {
                return matches.get(0);
            }
            if (matches.size() > 1) {
                ConsoleTheme.printInfo("Multiple buses matched '" + text + "':");
                ConsoleFormatter.printBusPickerList(matches);
                buses = matches;
                continue;
            }
            ConsoleTheme.printWarning("No bus matched '" + text + "'. Try a number or Bus ID.");
        }
    }

    private boolean handleViewBus(Scanner input) {
        Bus selected = selectBus(input, "VIEW BUS TECHNICAL DETAILS");
        if (selected == null) return false;
        ConsoleTheme.clearScreen();
        ConsoleTheme.printSectionHeader("BUS TECHNICAL PROFILE", MENU_WIDTH);
        ConsoleFormatter.printBus(selected);
        return true;
    }

    private boolean handleAddBus(Scanner input) {
        ConsoleTheme.clearScreen();
        ConsoleTheme.printSectionHeader("ADD BUS TECHNICAL DETAILS", MENU_WIDTH);

        String busId;
        while (true) {
            busId = ConsolePrompts.promptNonEmpty(input, "Enter bus identification (or 'back'): ");
            if (busId == null) return false;
            if (busService.findBus(busId) != null) {
                ConsoleTheme.printError("A record for bus ID '" + busId.trim() + "' already exists.");
                continue;
            }
            break;
        }

        Bus bus = new Bus(busId);
        String make = ConsolePrompts.promptOptional(input, "Enter make (e.g. Toyota, Yutong)");
        if (make == null) return false;
        String model = ConsolePrompts.promptOptional(input, "Enter model (e.g. Coaster)");
        if (model == null) return false;
        String year = ConsolePrompts.promptOptional(input, "Enter model year");
        if (year == null) return false;
        String seating = ConsolePrompts.promptOptional(input, "Enter seating capacity");
        if (seating == null) return false;

        String fuelType = ConsolePrompts.promptNonEmpty(input, "Enter fuel type (or 'back'): ");
        if (fuelType == null) return false;
        String engineDetails = ConsolePrompts.promptNonEmpty(input, "Enter engine details (or 'back'): ");
        if (engineDetails == null) return false;
        String enginePower = ConsolePrompts.promptNonEmpty(input, "Enter engine power (or 'back'): ");
        if (enginePower == null) return false;

        String engineTorque = ConsolePrompts.promptOptional(input, "Enter engine torque");
        if (engineTorque == null) return false;
        String transmission = ConsolePrompts.promptOptional(input, "Enter transmission");
        if (transmission == null) return false;
        String tankCapacity = ConsolePrompts.promptOptional(input, "Enter fuel tank capacity");
        if (tankCapacity == null) return false;

        String fuelConsumption = ConsolePrompts.promptNonEmpty(input, "Enter fuel consumption (or 'back'): ");
        if (fuelConsumption == null) return false;
        String source = ConsolePrompts.promptNonEmpty(input, "Enter information source (or 'back'): ");
        if (source == null) return false;
        String date = ConsolePrompts.promptDate(input, "Enter verification date (DD/MM/YYYY, 'today', or 'back'): ");
        if (date == null) return false;

        bus.setMake(emptyToNull(make));
        bus.setModel(emptyToNull(model));
        bus.setYear(emptyToNull(year));
        bus.setSeatingCapacity(emptyToNull(seating));
        bus.setFuelType(fuelType);
        bus.setEngineDetails(engineDetails);
        bus.setEnginePower(enginePower);
        bus.setEngineTorque(emptyToNull(engineTorque));
        bus.setTransmission(emptyToNull(transmission));
        bus.setFuelTankCapacity(emptyToNull(tankCapacity));
        bus.setFuelConsumption(fuelConsumption);
        bus.setInformationSource(source);
        bus.setVerificationDate(date);

        OperationResult result = busService.addBus(bus);
        printResult(result);
        if (result.isSuccessful()) {
            ConsoleFormatter.printBus(bus);
        }
        return true;
    }

    private boolean handleUpdateTechnicalDetails(Scanner input) {
        Bus bus = selectBus(input, "UPDATE BUS TECHNICAL DETAILS");
        if (bus == null) return false;

        ConsoleTheme.clearScreen();
        ConsoleTheme.printSectionHeader("EDITING: " + bus.getBusId(), MENU_WIDTH);
        ConsoleTheme.printInfo("Press Enter to keep the current value shown in [brackets].");
        System.out.println();

        String make = ConsolePrompts.promptWithDefault(input, "Make", bus.getMake());
        if (ConsolePrompts.BACK_SENTINEL.equals(make)) return false;
        String model = ConsolePrompts.promptWithDefault(input, "Model", bus.getModel());
        if (ConsolePrompts.BACK_SENTINEL.equals(model)) return false;
        String year = ConsolePrompts.promptWithDefault(input, "Year", bus.getYear());
        if (ConsolePrompts.BACK_SENTINEL.equals(year)) return false;
        String seating = ConsolePrompts.promptWithDefault(input, "Seating capacity", bus.getSeatingCapacity());
        if (ConsolePrompts.BACK_SENTINEL.equals(seating)) return false;
        String fuelType = ConsolePrompts.promptWithDefault(input, "Fuel type", bus.getFuelType());
        if (ConsolePrompts.BACK_SENTINEL.equals(fuelType)) return false;
        String engineDetails = ConsolePrompts.promptWithDefault(input, "Engine details", bus.getEngineDetails());
        if (ConsolePrompts.BACK_SENTINEL.equals(engineDetails)) return false;
        String enginePower = ConsolePrompts.promptWithDefault(input, "Engine power", bus.getEnginePower());
        if (ConsolePrompts.BACK_SENTINEL.equals(enginePower)) return false;
        String engineTorque = ConsolePrompts.promptWithDefault(input, "Engine torque", bus.getEngineTorque());
        if (ConsolePrompts.BACK_SENTINEL.equals(engineTorque)) return false;
        String transmission = ConsolePrompts.promptWithDefault(input, "Transmission", bus.getTransmission());
        if (ConsolePrompts.BACK_SENTINEL.equals(transmission)) return false;
        String tankCapacity = ConsolePrompts.promptWithDefault(input, "Fuel tank capacity", bus.getFuelTankCapacity());
        if (ConsolePrompts.BACK_SENTINEL.equals(tankCapacity)) return false;
        String fuelConsumption = ConsolePrompts.promptWithDefault(input, "Fuel consumption", bus.getFuelConsumption());
        if (ConsolePrompts.BACK_SENTINEL.equals(fuelConsumption)) return false;
        String source = ConsolePrompts.promptWithDefault(input, "Information source", bus.getInformationSource());
        if (ConsolePrompts.BACK_SENTINEL.equals(source)) return false;
        String date = ConsolePrompts.promptDateWithDefault(input, "Verification date", bus.getVerificationDate());
        if (date == null) return false;

        bus.setMake(emptyToNull(make));
        bus.setModel(emptyToNull(model));
        bus.setYear(emptyToNull(year));
        bus.setSeatingCapacity(emptyToNull(seating));
        bus.setFuelType(emptyToNull(fuelType));
        bus.setEngineDetails(emptyToNull(engineDetails));
        bus.setEnginePower(emptyToNull(enginePower));
        bus.setEngineTorque(emptyToNull(engineTorque));
        bus.setTransmission(emptyToNull(transmission));
        bus.setFuelTankCapacity(emptyToNull(tankCapacity));
        bus.setFuelConsumption(emptyToNull(fuelConsumption));
        bus.setInformationSource(emptyToNull(source));
        bus.setVerificationDate(emptyToNull(date));

        OperationResult result = busService.saveUpdatedBus(bus);
        printResult(result);
        if (result.isSuccessful()) {
            ConsoleFormatter.printBus(bus);
        }
        return true;
    }

    private boolean handleUpdateStatus(Scanner input) {
        Bus existing = selectBus(input, "UPDATE OPERATIONAL STATUS");
        if (existing == null) return false;

        ConsoleTheme.clearScreen();
        ConsoleTheme.printSectionHeader("STATUS: " + existing.getBusId(), MENU_WIDTH);
        System.out.println();
        System.out.println("  Current status: " + ConsoleTheme.formatStatus(existing.getOperationalStatus()));
        System.out.println("  " + ConsoleTheme.formatMenuItem(1, ConsoleTheme.formatStatus("In Service")));
        System.out.println("  " + ConsoleTheme.formatMenuItem(2, ConsoleTheme.formatStatus("Out of Service")));
        System.out.println("  " + ConsoleTheme.formatMenuItem(3, ConsoleTheme.formatStatus("Under Maintenance/Repair")));
        System.out.println("  " + ConsoleTheme.formatBackOption("Back"));

        Integer statusChoice = ConsolePrompts.readNumberInRangeOrBack(input,
                "Enter your choice (1-3): ", 1, 3);
        if (statusChoice == null) return false;

        String status;
        String reason = "";
        switch (statusChoice) {
            case 1:
                status = "In Service";
                break;
            case 2:
                status = "Out of Service";
                reason = ConsolePrompts.promptNonEmpty(input, "Enter verified reason for unavailability (or 'back'): ");
                if (reason == null) return false;
                break;
            case 3:
                status = "Under Maintenance/Repair";
                reason = ConsolePrompts.promptNonEmpty(input, "Enter verified reason for unavailability (or 'back'): ");
                if (reason == null) return false;
                break;
            default:
                throw new IllegalStateException("Status choice was not validated.");
        }

        OperationResult validation = statusService.validate(status, reason);
        if (!validation.isSuccessful()) {
            printResult(validation);
            return true;
        }

        String source = ConsolePrompts.promptWithDefault(input, "Information source", existing.getInformationSource());
        if (ConsolePrompts.BACK_SENTINEL.equals(source)) return false;
        String date = ConsolePrompts.promptDateWithDefault(input, "Verification date", existing.getVerificationDate());
        if (date == null) return false;

        printResult(busService.updateOperationalStatus(existing.getBusId(),
                statusService.normalizeStatus(status), reason, source, date));
        return true;
    }

    private boolean handleRecordMaintenance(Scanner input) {
        Bus selected = selectBus(input, "RECORD MAINTENANCE / REPAIRS");
        if (selected == null) return false;

        ConsoleTheme.clearScreen();
        ConsoleTheme.printSectionHeader("NEW MAINTENANCE: " + selected.getBusId(), MENU_WIDTH);

        String date = ConsolePrompts.promptDate(input, "Enter maintenance date (DD/MM/YYYY, 'today', or 'back'): ");
        if (date == null) return false;

        String type = promptMaintenanceType(input);
        if (type == null) return false;

        String description = ConsolePrompts.promptNonEmpty(input, "Enter repair description (or 'back'): ");
        if (description == null) return false;
        String parts = ConsolePrompts.promptOptional(input, "Enter parts replaced");
        if (parts == null) return false;
        if (parts.isEmpty()) parts = "None";
        String downtime = ConsolePrompts.promptNonEmpty(input, "Enter downtime (e.g. 2 hours, 1 day, or 'back'): ");
        if (downtime == null) return false;
        String source = ConsolePrompts.promptNonEmpty(input, "Enter information source (or 'back'): ");
        if (source == null) return false;

        MaintenanceRecord record = new MaintenanceRecord(selected.getBusId(), date, type,
                description, parts, downtime, source);
        OperationResult validation = maintenanceService.validateForOperation(record);
        if (!validation.isSuccessful()) {
            printResult(validation);
            return true;
        }
        OperationResult result = busService.recordMaintenance(record);
        printResult(result);
        if (result.isSuccessful()) {
            ConsoleFormatter.printMaintenanceRecord(record);
        }
        return true;
    }

    private String promptMaintenanceType(Scanner input) {
        String[] presets = {"Preventive", "Corrective", "Inspection", "Emergency"};
        System.out.println(ConsoleTheme.label("  Maintenance Type (pick 1-4 or type custom):"));
        for (int i = 0; i < presets.length; i++) {
            System.out.println("  " + ConsoleTheme.formatMenuItem(i + 1, presets[i]));
        }
        while (true) {
            System.out.print(ConsoleTheme.formatPrompt("Select [1-4] or type custom type (or 'back'): "));
            String value = input.nextLine().trim();
            if (ConsolePrompts.isBack(value)) return null;
            Integer num = InputValidator.parseInteger(value);
            if (num != null) {
                if (num >= 1 && num <= presets.length) {
                    return presets[num - 1];
                }
                ConsoleTheme.printError("Enter 1-" + presets.length + " or type a custom maintenance type.");
                continue;
            }
            if (InputValidator.isNonEmpty(value)) {
                return value;
            }
            ConsoleTheme.printWarning("Maintenance type cannot be empty.");
        }
    }

    private boolean handleViewMaintenanceHistory(Scanner input) {
        Bus selected = selectBus(input, "VIEW MAINTENANCE HISTORY");
        if (selected == null) return false;
        ConsoleTheme.clearScreen();
        ConsoleTheme.printSectionHeader("MAINTENANCE HISTORY: " + selected.getBusId(), MENU_WIDTH);
        List<MaintenanceRecord> history = busService.getMaintenanceHistory(selected.getBusId());
        if (history.isEmpty()) {
            ConsoleTheme.printInfo("No maintenance records found for bus ID: " + selected.getBusId());
            return true;
        }
        return displayPagedMaintenanceRecords(input, "MAINTENANCE HISTORY: " + selected.getBusId(), history);
    }

    private boolean viewAllBuses(Scanner input) {
        ConsoleTheme.clearScreen();
        ConsoleTheme.printSectionHeader("ALL FLEET BUSES", MENU_WIDTH);
        List<Bus> buses = busService.getAllBuses();
        ConsoleFormatter.printBusTable(buses);
        ConsoleFormatter.printDashboard(dashboardService.summarize(buses));
        if (buses.isEmpty()) {
            return true;
        }

        System.out.println();
        System.out.print(ConsoleTheme.formatPrompt("Enter a Bus ID to inspect details, or press Enter for main menu: "));
        String text = input.nextLine().trim();
        if (text.isEmpty() || ConsolePrompts.isBack(text)) {
            return false;
        }
        Bus bus = busService.findBus(text);
        if (bus == null) {
            List<Bus> matches = busService.searchBuses(text);
            if (matches.size() == 1) {
                bus = matches.get(0);
            }
        }
        if (bus == null) {
            ConsoleTheme.printWarning("No bus found for '" + text + "'.");
        } else {
            ConsoleTheme.clearScreen();
            ConsoleTheme.printSectionHeader("BUS TECHNICAL PROFILE", MENU_WIDTH);
            ConsoleFormatter.printBus(bus);
        }
        return true;
    }

    private boolean viewAllMaintenanceRecords(Scanner input) {
        ConsoleTheme.clearScreen();
        ConsoleTheme.printSectionHeader("ALL MAINTENANCE RECORDS", MENU_WIDTH);
        List<MaintenanceRecord> records = busService.getAllMaintenanceRecords();
        if (records.isEmpty()) {
            ConsoleTheme.printInfo("No maintenance records have been recorded yet.");
            return true;
        }
        return displayPagedMaintenanceRecords(input, "ALL MAINTENANCE RECORDS", records);
    }

    private boolean displayPagedMaintenanceRecords(Scanner input, String headerTitle,
                                                   List<MaintenanceRecord> records) {
        final int pageSize = 2;
        int totalPages = (records.size() + pageSize - 1) / pageSize;
        for (int page = 0; page < totalPages; page++) {
            if (page > 0) {
                ConsoleTheme.clearScreen();
                ConsoleTheme.printSectionHeader(headerTitle, MENU_WIDTH);
            }
            ConsoleTheme.printInfo("Showing " + records.size() + " record(s) — Page "
                    + (page + 1) + " of " + totalPages);
            int start = page * pageSize;
            int end = Math.min(start + pageSize, records.size());
            for (int i = start; i < end; i++) {
                ConsoleFormatter.printMaintenanceRecord(records.get(i));
            }
            if (page < totalPages - 1) {
                if (!ConsolePrompts.pauseForNextPage(input, page + 1, totalPages)) {
                    return false;
                }
            }
        }
        return true;
    }

    private void printResult(OperationResult result) {
        if (result.isSuccessful()) {
            ConsoleTheme.printSuccess(result.getMessage());
        } else {
            ConsoleTheme.printError(result.getMessage());
        }
    }

    private boolean searchBuses(Scanner input) {
        while (true) {
            ConsoleTheme.clearScreen();
            ConsoleTheme.printSectionHeader("SEARCH BUSES & MAINTENANCE", MENU_WIDTH);
            System.out.print(ConsoleTheme.formatPrompt(
                    "Search any keyword(s) (e.g. 'toyota diesel', 'oil', or 'back'): "));
            String query = input.nextLine().trim();
            if (ConsolePrompts.isBack(query)) return false;
            if (query.isEmpty()) {
                ConsoleTheme.printWarning("Enter a search keyword or type 'back'.");
                ConsolePrompts.pauseForEnter(input);
                continue;
            }

            List<Bus> busMatches = busService.searchBuses(query);
            List<MaintenanceRecord> maintMatches = busService.searchMaintenance(query);

            if (busMatches.isEmpty() && maintMatches.isEmpty()) {
                ConsoleTheme.printWarning("No buses or maintenance records matched: " + query);
                System.out.println();
                System.out.print(ConsoleTheme.formatPrompt("Press 'S' for another search, or Enter for menu: "));
                String next = input.nextLine().trim();
                if ("s".equalsIgnoreCase(next)) continue;
                return false;
            }

            if (!busMatches.isEmpty()) {
                ConsoleTheme.printSuccess("Matching buses (" + busMatches.size() + "):");
                ConsoleFormatter.printNumberedBusTable(busMatches);
            }
            if (!maintMatches.isEmpty()) {
                System.out.println();
                ConsoleTheme.printSuccess("Matching maintenance records (" + maintMatches.size() + "):");
                ConsoleFormatter.printNumberedMaintenanceTable(maintMatches);
            }

            System.out.println();
            String inspectHint = busMatches.isEmpty() ? "" : "[1-" + busMatches.size() + "/ID] Inspect bus  |  ";
            System.out.println(ConsoleTheme.muted("  Actions: " + inspectHint
                    + "[E] Export results  |  [S] New search  |  [Enter] Menu"));
            System.out.print(ConsoleTheme.formatPrompt("Action: "));
            String action = input.nextLine().trim();

            if (action.isEmpty() || ConsolePrompts.isBack(action)) {
                return false;
            }
            if ("s".equalsIgnoreCase(action) || "search".equalsIgnoreCase(action)) {
                continue;
            }
            if ("e".equalsIgnoreCase(action) || "export".equalsIgnoreCase(action)) {
                exportDatasetsWizard(input, busMatches, maintMatches);
                return true;
            }

            Bus chosen = null;
            Integer rowNum = InputValidator.parseInteger(action);
            if (rowNum != null && rowNum >= 1 && rowNum <= busMatches.size()) {
                chosen = busMatches.get(rowNum - 1);
            } else {
                chosen = busService.findBus(action);
            }
            if (chosen == null) {
                ConsoleTheme.printWarning("No bus found for '" + action + "'.");
            } else {
                ConsoleTheme.clearScreen();
                ConsoleTheme.printSectionHeader("BUS TECHNICAL PROFILE", MENU_WIDTH);
                ConsoleFormatter.printBus(chosen);
            }
            return true;
        }
    }

    private boolean handleImport(Scanner input) {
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

    private boolean handleExport(Scanner input) {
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
    private void exportDatasetsWizard(Scanner input, List<Bus> buses, List<MaintenanceRecord> records) {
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
