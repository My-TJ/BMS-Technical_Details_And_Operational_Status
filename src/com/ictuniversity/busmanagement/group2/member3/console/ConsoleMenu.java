package com.ictuniversity.busmanagement.group2.console;

import com.ictuniversity.busmanagement.group2.domain.Bus;
import com.ictuniversity.busmanagement.group2.domain.MaintenanceRecord;
import com.ictuniversity.busmanagement.group2.service.BusService;
import com.ictuniversity.busmanagement.group2.service.DashboardService;
import com.ictuniversity.busmanagement.group2.service.MaintenanceService;
import com.ictuniversity.busmanagement.group2.service.OperationResult;
import com.ictuniversity.busmanagement.group2.service.OperationalStatusService;
import java.util.List;
import java.util.Scanner;

/** Displays and dispatches the Group 2 console menu. */
public class ConsoleMenu {
    private final BusService busService;
    private final MaintenanceService maintenanceService;
    private final OperationalStatusService statusService;
    private final DashboardService dashboardService;

    public ConsoleMenu(BusService busService) {
        this.busService = busService;
        this.maintenanceService = new MaintenanceService();
        this.statusService = new OperationalStatusService();
        this.dashboardService = new DashboardService();
    }

    public void run(Scanner input) {
        busService.loadPreloadedBuses();
        boolean running = true;

        while (running) {
            printMenu();
            int choice = ConsolePrompts.readNumberInRange(input, "Enter your choice: ", 1, 11);

            switch (choice) {
                case 1: handleAddBus(input); break;
                case 2:
                    System.out.print("Enter bus identification: ");
                    printBus(input.nextLine());
                    break;
                case 3:
                    searchBuses(input);
                    break;
                case 4: handleUpdateTechnicalDetails(input); break;
                case 5: handleUpdateStatus(input); break;
                case 6: handleRecordMaintenance(input); break;
                case 7:
                    System.out.print("Enter bus identification: ");
                    viewMaintenanceHistory(input.nextLine().trim());
                    break;
                case 8: viewAllBuses(); break;
                case 9: viewAllMaintenanceRecords(); break;
                case 10:
                    ConsoleFormatter.printDashboard(dashboardService.summarize(busService.getAllBuses()));
                    break;
                case 11:
                    System.out.println("Exiting Group 2 System. Goodbye!");
                    running = false;
                    break;
                default:
                    System.out.println("Invalid choice. Please enter a number from 1 to 11.");
            }
        }
    }

    private void printMenu() {
        System.out.println("\n==================================================");
        System.out.println("                 ICT UNIVERSITY                   ");
        System.out.println("             BUS MANAGEMENT SYSTEM                ");
        System.out.println("==================================================");
        System.out.println(" GROUP 2: TECHNICAL DETAILS AND OPERATIONAL STATUS");
        System.out.println("==================================================");
        System.out.println("                  MAIN MENU                       ");
        System.out.println("1. Add Bus Technical Details");
        System.out.println("2. View Bus Technical Details");
        System.out.println("3. Search for a Bus");
        System.out.println("4. Update Bus Technical Details");
        System.out.println("5. Update Operational Status");
        System.out.println("6. Record Maintenance/Repairs");
        System.out.println("7. View Maintenance History");
        System.out.println("8. View All Buses");
        System.out.println("9. View All Maintenance Records");
        System.out.println("10. View Dashboard");
        System.out.println("11. Exit");
        System.out.println("==================================================");
    }

    private void printBus(String busId) {
        Bus bus = busService.findBus(busId);
        if (bus == null) {
            System.out.println("No record found for bus ID: " + busId);
        } else {
            ConsoleFormatter.printBus(bus);
        }
    }

    private void handleAddBus(Scanner input) {
        System.out.println("----------------------------------------");
        System.out.println("       ADD BUS TECHNICAL DETAILS        ");
        System.out.println("----------------------------------------");
        String busId = ConsolePrompts.promptNonEmpty(input, "Enter bus identification: ");

        Bus bus = new Bus(busId);
        bus.setFuelType(ConsolePrompts.promptNonEmpty(input, "Enter fuel type: "));
        bus.setEngineDetails(ConsolePrompts.promptNonEmpty(input, "Enter engine details: "));
        bus.setEnginePower(ConsolePrompts.promptNonEmpty(input, "Enter engine power: "));
        bus.setFuelConsumption(ConsolePrompts.promptNonEmpty(input, "Enter fuel consumption: "));
        bus.setInformationSource(ConsolePrompts.promptNonEmpty(input, "Enter information source: "));
        bus.setVerificationDate(ConsolePrompts.promptDate(input, "Enter verification date (DD/MM/YYYY): "));

        printResult(busService.addBus(bus));
    }

    private void handleUpdateTechnicalDetails(Scanner input) {
        String busId = ConsolePrompts.promptNonEmpty(input, "Enter bus identification: ");
        if (busService.findBus(busId) == null) {
            System.out.println("No record found for bus ID: " + busId);
            return;
        }

        String fuelType = ConsolePrompts.promptNonEmpty(input, "Enter fuel type: ");
        String engineDetails = ConsolePrompts.promptNonEmpty(input, "Enter engine details: ");
        String enginePower = ConsolePrompts.promptNonEmpty(input, "Enter engine power: ");
        String fuelConsumption = ConsolePrompts.promptNonEmpty(input, "Enter fuel consumption: ");
        String source = ConsolePrompts.promptNonEmpty(input, "Enter information source: ");
        String date = ConsolePrompts.promptDate(input, "Enter verification date (DD/MM/YYYY): ");

        printResult(busService.updateTechnicalDetails(busId, fuelType, engineDetails,
                enginePower, fuelConsumption, source, date));
    }

    private void handleUpdateStatus(Scanner input) {
        System.out.println("----------------------------------------");
        System.out.println("       UPDATE OPERATIONAL STATUS        ");
        System.out.println("----------------------------------------");
        String busId = ConsolePrompts.promptNonEmpty(input, "Enter bus identification: ");
        if (busService.findBus(busId) == null) {
            System.out.println("No record found for bus ID: " + busId);
            return;
        }

        System.out.println("1. In Service");
        System.out.println("2. Out of Service");
        System.out.println("3. Under Maintenance/Repair");
        int statusChoice = ConsolePrompts.readNumberInRange(input, "Enter your choice: ", 1, 3);

        String status;
        String reason = "";
        switch (statusChoice) {
            case 1: status = "In Service"; break;
            case 2:
                status = "Out of Service";
                reason = ConsolePrompts.promptNonEmpty(input, "Enter verified reason for unavailability: ");
                break;
            case 3:
                status = "Under Maintenance/Repair";
                reason = ConsolePrompts.promptNonEmpty(input, "Enter verified reason for unavailability: ");
                break;
            default:
                throw new IllegalStateException("Status choice was not validated.");
        }

        OperationResult validation = statusService.validate(status, reason);
        if (!validation.isSuccessful()) {
            printResult(validation);
            return;
        }

        String source = ConsolePrompts.promptNonEmpty(input, "Enter information source: ");
        String date = ConsolePrompts.promptDate(input, "Enter verification date (DD/MM/YYYY): ");
        printResult(busService.updateOperationalStatus(busId,
                statusService.normalizeStatus(status), reason, source, date));
    }

    private void handleRecordMaintenance(Scanner input) {
        String busId = ConsolePrompts.promptNonEmpty(input, "Enter bus identification: ");
        if (busService.findBus(busId) == null) {
            System.out.println("No record found for bus ID: " + busId + " — add its technical details first.");
            return;
        }

        String date = ConsolePrompts.promptDate(input, "Enter maintenance date (DD/MM/YYYY): ");
        String type = ConsolePrompts.promptNonEmpty(input, "Enter maintenance type: ");
        String description = ConsolePrompts.promptNonEmpty(input, "Enter repair description: ");
        String parts = ConsolePrompts.promptNonEmpty(input, "Enter parts replaced: ");
        String downtime = ConsolePrompts.promptNonEmpty(input, "Enter downtime: ");
        String source = ConsolePrompts.promptNonEmpty(input, "Enter information source: ");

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
            System.out.println("No record found for bus ID: " + busId);
            return;
        }
        List<MaintenanceRecord> history = busService.getMaintenanceHistory(busId);
        if (history.isEmpty()) {
            System.out.println("No maintenance records found for bus ID: " + busId);
            return;
        }
        for (MaintenanceRecord record : history) {
            ConsoleFormatter.printMaintenanceRecord(record);
        }
    }

    private void viewAllBuses() {
        ConsoleFormatter.printBusTable(busService.getAllBuses());
        ConsoleFormatter.printDashboard(dashboardService.summarize(busService.getAllBuses()));
    }

    private void viewAllMaintenanceRecords() {
        List<MaintenanceRecord> records = busService.getAllMaintenanceRecords();
        if (records.isEmpty()) {
            System.out.println("No maintenance records have been recorded yet.");
            return;
        }
        for (MaintenanceRecord record : records) {
            ConsoleFormatter.printMaintenanceRecord(record);
        }
    }

    private void printResult(OperationResult result) {
        System.out.println(result.getMessage());
    }

    private void searchBuses(Scanner input) {
        System.out.print("Search by ID, make, model, status, or fuel type: ");
        String query = input.nextLine().trim();
        List<Bus> matches = busService.searchBuses(query);
        if (matches.isEmpty()) {
            System.out.println("No buses matched: " + query);
            return;
        }
        ConsoleFormatter.printBusTable(matches);
    }
}
