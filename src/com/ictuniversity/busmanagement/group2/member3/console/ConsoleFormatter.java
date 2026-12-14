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

    private static void printIfAvailable(String label, String value) {
        if (value != null && !value.trim().isEmpty()) {
            System.out.println(label + value);
        }
    }

    private static void printValue(String label, String value) {
        System.out.println(label + (value == null || value.trim().isEmpty()
                ? "Pending confirmation" : value));
    }
}
