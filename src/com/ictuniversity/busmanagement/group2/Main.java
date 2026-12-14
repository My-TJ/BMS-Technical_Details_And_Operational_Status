/*
 * RESTRUCTURING NOTES — LEGACY ENTRY POINT
 * Keep package/root entry point temporarily so build.sh and run.sh remain compatible.
 * Remove: menu formatting, Scanner parsing, validation, and switch handlers should move.
 * Separate: startup to ApplicationBootstrap; menu to ConsoleMenu; prompts to
 * ConsolePrompts/ConsoleInputReader; parsing to InputValidator; output to ConsoleFormatter.
 * Owner: Member 3 (console interface), with Member 2 for dependency wiring.
 */
package com.ictuniversity.busmanagement.group2;

import java.util.Scanner;
import java.text.ParsePosition;
import java.text.SimpleDateFormat;

/**
 * Entry point and console interface for Group 2:
 * Technical details and operational status of ICT University buses.
 *
 * @author Group 2 - ICT University
 * @version 1.0
 */
public class Main {

    /**
     * Starts the main menu loop and handles user interactions.
     *
     * @param args Command-line arguments (not used)
     */
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        BusManager manager = new BusManager();
        manager.loadPreloadedBuses();
        boolean running = true;

        while (running) {
            printMenu();
            int choice = readNumberInRange(input, "Enter your choice: ", 1, 10);

            switch (choice) {
                case 1:
                    handleAddBus(input, manager);
                    break;
                case 2:
                    System.out.print("Enter bus identification: ");
                    manager.searchBus(input.nextLine().trim());
                    break;
                case 3:
                    System.out.print("Enter bus identification: ");
                    manager.searchBus(input.nextLine().trim());
                    break;
                case 4:
                    handleUpdateTechnicalDetails(input, manager);
                    break;
                case 5:
                    handleUpdateStatus(input, manager);
                    break;
                case 6:
                    handleRecordMaintenance(input, manager);
                    break;
                case 7:
                    System.out.print("Enter bus identification: ");
                    manager.viewMaintenanceHistory(input.nextLine().trim());
                    break;
                case 8:
                    manager.viewAllBuses();
                    break;
                case 9:
                    manager.viewAllMaintenanceRecords();
                    break;
                case 10:
                    System.out.println("Exiting Group 2 System. Goodbye!");
                    running = false;
                    break;
                default:
                    System.out.println("Invalid choice. Please enter a number from 1 to 10.");
            }
        }
        input.close();
    }

    private static void printMenu() {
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
        System.out.println("10. Exit");
        System.out.println("==================================================");
    }

    private static int readNumberInRange(Scanner input, String message, int minimum, int maximum) {
        while (true) {
            System.out.print(message);
            try {
                int number = Integer.parseInt(input.nextLine().trim());
                if (number >= minimum && number <= maximum) {
                    return number;
                }
            } catch (NumberFormatException e) {
                // Ask again when the input is not an integer.
            }
            System.out.println("Please enter a whole number from " + minimum + " to " + maximum + ".");
        }
    }

    private static String promptDate(Scanner input, String message) {
        SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy");
        format.setLenient(false);
        while (true) {
            System.out.print(message);
            String text = input.nextLine().trim();
            ParsePosition position = new ParsePosition(0);
            if (text.matches("\\d{2}/\\d{2}/\\d{4}")
                    && format.parse(text, position) != null && position.getIndex() == text.length()) {
                return text;
            }
            System.out.println("Please enter a valid date in DD/MM/YYYY format (for example, 25/12/2026).");
        }
    }

    private static String promptNonEmpty(Scanner input, String message) {
        while (true) {
            System.out.print(message);
            String text = input.nextLine().trim();
            if (!text.isEmpty()) {
                return text;
            }
            System.out.println("This field cannot be empty. Type 'Pending confirmation' if unavailable.");
        }
    }

    private static void handleAddBus(Scanner input, BusManager manager) {
        System.out.println("----------------------------------------");
        System.out.println("       ADD BUS TECHNICAL DETAILS        ");
        System.out.println("----------------------------------------");
        String busId = promptNonEmpty(input, "Enter bus identification: ");

        if (manager.findBus(busId) != null) {
            System.out.println("Error: Bus ID '" + busId + "' already exists.");
            return;
        }

        Bus bus = new Bus(busId);
        bus.setFuelType(promptNonEmpty(input, "Enter fuel type: "));
        bus.setEngineDetails(promptNonEmpty(input, "Enter engine details: "));
        bus.setEnginePower(promptNonEmpty(input, "Enter engine power: "));
        bus.setFuelConsumption(promptNonEmpty(input, "Enter fuel consumption: "));
        bus.setInformationSource(promptNonEmpty(input, "Enter information source: "));
        bus.setVerificationDate(promptDate(input, "Enter verification date (DD/MM/YYYY): "));

        manager.addBus(bus);
    }

    private static void handleUpdateTechnicalDetails(Scanner input, BusManager manager) {
        String busId = promptNonEmpty(input, "Enter bus identification: ");
        if (manager.findBus(busId) == null) {
            System.out.println("No record found for bus ID: " + busId);
            return;
        }

        String fuelType = promptNonEmpty(input, "Enter fuel type: ");
        String engineDetails = promptNonEmpty(input, "Enter engine details: ");
        String enginePower = promptNonEmpty(input, "Enter engine power: ");
        String fuelConsumption = promptNonEmpty(input, "Enter fuel consumption: ");
        String source = promptNonEmpty(input, "Enter information source: ");
        String date = promptDate(input, "Enter verification date (DD/MM/YYYY): ");

        manager.updateTechnicalDetails(busId, fuelType, engineDetails, enginePower,
                fuelConsumption, source, date);
    }

    private static void handleUpdateStatus(Scanner input, BusManager manager) {
        System.out.println("----------------------------------------");
        System.out.println("       UPDATE OPERATIONAL STATUS        ");
        System.out.println("----------------------------------------");
        String busId = promptNonEmpty(input, "Enter bus identification: ");
        if (manager.findBus(busId) == null) {
            System.out.println("No record found for bus ID: " + busId);
            return;
        }

        System.out.println("1. In Service");
        System.out.println("2. Out of Service");
        System.out.println("3. Under Maintenance/Repair");
        int statusChoice = readNumberInRange(input, "Enter your choice: ", 1, 3);

        String status;
        String reason = "";

        switch (statusChoice) {
            case 1:
                status = "In Service";
                break;
            case 2:
                status = "Out of Service";
                reason = promptNonEmpty(input, "Enter verified reason for unavailability: ");
                break;
            case 3:
                status = "Under Maintenance/Repair";
                reason = promptNonEmpty(input, "Enter verified reason for unavailability: ");
                break;
            default:
                throw new IllegalStateException("The status choice was not validated.");
        }

        String source = promptNonEmpty(input, "Enter information source: ");
        String date = promptDate(input, "Enter verification date (DD/MM/YYYY): ");

        manager.updateOperationalStatus(busId, status, reason, source, date);
    }

    private static void handleRecordMaintenance(Scanner input, BusManager manager) {
        String busId = promptNonEmpty(input, "Enter bus identification: ");
        if (manager.findBus(busId) == null) {
            System.out.println("No record found for bus ID: " + busId + " — add its technical details first.");
            return;
        }

        String date = promptDate(input, "Enter maintenance date (DD/MM/YYYY): ");
        String type = promptNonEmpty(input, "Enter maintenance type: ");
        String description = promptNonEmpty(input, "Enter repair description: ");
        String parts = promptNonEmpty(input, "Enter parts replaced: ");
        String downtime = promptNonEmpty(input, "Enter downtime: ");
        String source = promptNonEmpty(input, "Enter information source: ");

        MaintenanceRecord record = new MaintenanceRecord(busId, date, type, description,
                parts, downtime, source);
        manager.recordMaintenance(record);
    }
}
