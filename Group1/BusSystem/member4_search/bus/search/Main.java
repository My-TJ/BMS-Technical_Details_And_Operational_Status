import bus.model.Bus;
import bus.add.BusAdder;
import bus.add.BusViewer;
import bus.update.BusUpdater;
import bus.search.BusSearcher;

import java.util.ArrayList;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        ArrayList<Bus> buses = new ArrayList<Bus>();
        Scanner input = new Scanner(System.in);
        boolean running = true;

        while (running) {
            System.out.println();
            System.out.println("===== ICT UNIVERSITY BUS REGISTER (Group 1) =====");
            System.out.println("1. Add a bus");
            System.out.println("2. View all buses");
            System.out.println("3. Update a bus");
            System.out.println("4. Search buses");
            System.out.println("0. Exit");
            System.out.print("Choose: ");
            String choice = input.nextLine().trim();

            switch (choice) {
                case "1":
                    addBus(buses, input);
                    break;
                case "2":
                    BusViewer.viewAll(buses);
                    break;
                case "3":
                    updateBus(buses, input);
                    break;
                case "4":
                    searchBus(buses, input);
                    break;
                case "0":
                    running = false;
                    break;
                default:
                    System.out.println("Invalid choice, try again.");
            }
        }
        System.out.println("Goodbye.");
        input.close();
    }

    private static void addBus(ArrayList<Bus> buses, Scanner input) {
        System.out.print("Plate number: ");
        String plate = input.nextLine().trim();
        if (plate.isEmpty()) {
            System.out.println("Plate number cannot be empty.");
            return;
        }
        System.out.print("Make: ");
        String make = input.nextLine().trim();
        System.out.print("Model: ");
        String model = input.nextLine().trim();
        System.out.print("Colour: ");
        String colour = input.nextLine().trim();

        int capacity = readCapacity(input);

        System.out.print("Photo file path (type N/A if not authorised): ");
        String photo = input.nextLine().trim();
        System.out.print("Other identifying details: ");
        String other = input.nextLine().trim();

        Bus bus = new Bus(plate, make, model, colour, capacity, photo, other);
        if (BusAdder.addBus(buses, bus)) {
            System.out.println("Bus added.");
        } else {
            System.out.println("A bus with that plate number already exists.");
        }
    }

    private static int readCapacity(Scanner input) {
        while (true) {
            System.out.print("Seating capacity: ");
            try {
                int seats = Integer.parseInt(input.nextLine().trim());
                if (seats > 0)
                    return seats;
            } catch (NumberFormatException e) {
                // fall through to the message below
            }
            System.out.println("Please enter a whole number greater than 0.");
        }
    }

    private static void updateBus(ArrayList<Bus> buses, Scanner input) {
        System.out.print("Plate number of the bus to update: ");
        String plate = input.nextLine().trim();
        Bus bus = BusUpdater.findByPlate(buses, plate);
        if (bus == null) {
            System.out.println("Bus not found.");
            return;
        }
        BusViewer.viewBus(bus);
        System.out.println("What do you want to change?");
        System.out.println("1. Make  2. Model  3. Colour  4. Capacity  5. Photo path  6. Other details");
        System.out.print("Choose: ");
        int field;
        try {
            field = Integer.parseInt(input.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid choice.");
            return;
        }
        System.out.print("New value: ");
        String value = input.nextLine().trim();

        if (BusUpdater.updateField(buses, plate, field, value)) {
            System.out.println("Bus updated.");
        } else {
            System.out.println("Update failed (check the field number and the value).");
        }
    }

    private static void searchBus(ArrayList<Bus> buses, Scanner input) {
        System.out.println("Search by: 1. Plate number  2. Make  3. Colour");
        System.out.print("Choose: ");
        String how = input.nextLine().trim();
        System.out.print("Type what to look for: ");
        String keyword = input.nextLine().trim();

        ArrayList<Bus> results;
        if (how.equals("1")) {
            results = BusSearcher.searchByPlate(buses, keyword);
        } else if (how.equals("2")) {
            results = BusSearcher.searchByMake(buses, keyword);
        } else if (how.equals("3")) {
            results = BusSearcher.searchByColour(buses, keyword);
        } else {
            System.out.println("Invalid choice.");
            return;
        }

        if (results.isEmpty()) {
            System.out.println("No matching bus found.");
        } else {
            System.out.println(results.size() + " bus(es) found:");
            for (Bus b : results) {
                BusViewer.viewBus(b);
            }
        }
    }
}