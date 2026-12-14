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
    private final ImportWizard importWizard;
    private final ExportWizard exportWizard;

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
        this.importWizard = new ImportWizard(busService, new DataImportService());
        this.exportWizard = new ExportWizard(busService);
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
                    pauseAfter = importWizard.handleImport(input);
                    break;
                case 12:
                    pauseAfter = exportWizard.handleExport(input);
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
                exportWizard.exportDatasetsWizard(input, busMatches, maintMatches);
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


    private String emptyToNull(String value) {
        return value == null || value.trim().isEmpty() ? null : value.trim();
    }
}
