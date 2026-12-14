package com.ictuniversity.busmanagement.group2.console;

import com.ictuniversity.busmanagement.group2.domain.Bus;
import com.ictuniversity.busmanagement.group2.domain.MaintenanceRecord;

/** Formats domain records for console presentation. */
public class ConsoleFormatter {
    public static void printBus(Bus bus) {
        if (bus == null) {
            return;
        }
        System.out.println("----------------------------------------");
        System.out.println("Bus ID            : " + bus.getBusId());
        printIfAvailable("Make              : ", bus.getMake());
        printIfAvailable("Model             : ", bus.getModel());
        printIfAvailable("Year              : ", bus.getYear());
        printValue("Fuel Type         : ", bus.getFuelType());
        printValue("Engine Details    : ", bus.getEngineDetails());
        printValue("Engine Power      : ", bus.getEnginePower());
        printIfAvailable("Engine Torque     : ", bus.getEngineTorque());
        printIfAvailable("Transmission      : ", bus.getTransmission());
        printIfAvailable("Fuel Tank Capacity: ", bus.getFuelTankCapacity());
        printValue("Fuel Consumption  : ", bus.getFuelConsumption());
        printIfAvailable("Seating Capacity  : ", bus.getSeatingCapacity());
        printValue("Information Source: ", bus.getInformationSource());
        printValue("Verification Date : ", bus.getVerificationDate());
        printValue("Operational Status: ", bus.getOperationalStatus());
        if (bus.getOperationalStatus() != null
                && !bus.getOperationalStatus().equals("In Service")) {
            printValue("Reason            : ", bus.getReasonForUnavailability());
        }
        System.out.println("----------------------------------------");
    }

    public static void printMaintenanceRecord(MaintenanceRecord record) {
        if (record == null) {
            return;
        }
        System.out.println("----------------------------------------");
        System.out.println("Bus ID            : " + record.getBusId());
        System.out.println("Maintenance Date  : " + record.getMaintenanceDate());
        System.out.println("Maintenance Type  : " + record.getMaintenanceType());
        System.out.println("Repair Description: " + record.getRepairDescription());
        System.out.println("Parts Replaced    : " + record.getPartsReplaced());
        System.out.println("Downtime          : " + record.getDowntime());
        System.out.println("Information Source: " + record.getInformationSource());
        System.out.println("----------------------------------------");
    }

    public static void printBusTable(java.util.List<Bus> buses) {
        if (buses == null || buses.isEmpty()) {
            System.out.println("No buses have been recorded yet.");
            return;
        }
        System.out.println("--------------------------------------------------------------");
        System.out.printf("%-16s %-12s %-16s %-20s%n",
                "BUS ID", "MAKE", "MODEL", "STATUS");
        System.out.println("--------------------------------------------------------------");
        for (Bus bus : buses) {
            System.out.printf("%-16s %-12s %-16s %-20s%n",
                    safe(bus.getBusId()), safe(bus.getMake()), safe(bus.getModel()),
                    safe(bus.getOperationalStatus()));
        }
        System.out.println("--------------------------------------------------------------");
    }

    public static void printDashboard(java.util.Map<String, Integer> counts) {
        System.out.println("==================================================");
        System.out.println("                 STATUS DASHBOARD                 ");
        System.out.println("==================================================");
        int total = 0;
        for (java.util.Map.Entry<String, Integer> entry : counts.entrySet()) {
            int count = entry.getValue();
            total += count;
            System.out.printf("%-24s %d%n", entry.getKey(), count);
        }
        System.out.println("--------------------------------------------------");
        System.out.printf("%-24s %d%n", "Total", total);
        System.out.println("==================================================");
    }

    private static void printIfAvailable(String label, String value) {
        if (value != null && !value.trim().isEmpty()) {
            System.out.println(label + value);
        }
    }

    private static void printValue(String label, String value) {
        System.out.println(label + (value == null || value.trim().isEmpty()
                ? "Pending confirmation" : value));
    }

    private static String safe(String value) {
        return value == null || value.trim().isEmpty() ? "Pending" : value.trim();
    }
}
