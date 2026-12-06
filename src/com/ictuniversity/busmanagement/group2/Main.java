package com.ictuniversity.busmanagement.group2;

import java.util.Scanner;

/**
 * Point d'entree et interface console du Groupe 2 :
 * Details techniques et etat operationnel des bus de l'ICT University.
 *
 * @author Groupe 2 - ICT University
 * @version 1.0
 */
public class Main {

    /**
     * Lance la boucle du menu principal et gere les interactions utilisateur.
     *
     * @param args Arguments de la ligne de commande (non utilises)
     */
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        BusManager manager = new BusManager();
        boolean running = true;

        while (running) {
            printMenu();
            int choice = readMenuChoice(input);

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
        System.out.print("Enter your choice: ");
    }

    private static int readMenuChoice(Scanner input) {
        try {
            return Integer.parseInt(input.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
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
        bus.setVerificationDate(promptNonEmpty(input, "Enter verification date (DD/MM/YYYY): "));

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
        String date = promptNonEmpty(input, "Enter verification date (DD/MM/YYYY): ");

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
        System.out.print("Enter your choice: ");
        int statusChoice = readMenuChoice(input);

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
                System.out.println("Invalid status choice.");
                return;
        }

        String source = promptNonEmpty(input, "Enter information source: ");
        String date = promptNonEmpty(input, "Enter verification date (DD/MM/YYYY): ");

        manager.updateOperationalStatus(busId, status, reason, source, date);
    }

    private static void handleRecordMaintenance(Scanner input, BusManager manager) {
        String busId = promptNonEmpty(input, "Enter bus identification: ");
        if (manager.findBus(busId) == null) {
            System.out.println("No record found for bus ID: " + busId + " — add its technical details first.");
            return;
        }

        String date = promptNonEmpty(input, "Enter maintenance date (DD/MM/YYYY): ");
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