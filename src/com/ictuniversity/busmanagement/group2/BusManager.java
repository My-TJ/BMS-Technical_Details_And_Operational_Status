/*
 * RESTRUCTURING NOTES — COMPATIBILITY FACADE
 * Retain only until the extraction is complete and tested.
 * Add: typed OperationResult and repository-backed service delegation.
 * Remove: direct ArrayLists, System.out calls, and JSON-loading duplication.
 * Separate: bus operations to BusService, maintenance to MaintenanceService,
 * status rules to OperationalStatusService, and summaries to DashboardService.
 * Owner: Member 2 (business logic), with Member 1 for persistence contracts.
 */
package com.ictuniversity.busmanagement.group2;

import java.util.ArrayList;

/**
 * Manages storage, search, and updates to technical details,
 * operational status, and maintenance history for ICT University buses.
 *
 * @author Group 2 - ICT University
 * @version 1.0
 */
public class BusManager {

    private ArrayList<Bus> buses;
    private ArrayList<MaintenanceRecord> maintenanceRecords;

    /**
     * Constructor: initializes two empty lists for buses and maintenance records.
     */
    public BusManager() {
        buses = new ArrayList<>();
        maintenanceRecords = new ArrayList<>();
    }

    /**
     * Adds the bus information currently stored in buses.json.
     * Edit these values when the preloaded bus information changes.
     */
    public void loadPreloadedBuses() {
        // The Yutong bus has an ID and make, but its other details are not confirmed yet.
        Bus yutong = new Bus("BUS-YUTONG-01");
        yutong.setMake("Yutong");
        yutong.setOperationalStatus("in Service");
        buses.add(yutong);

        // These are the verified reference details available for the Toyota Coaster.
        Bus coaster = new Bus("BUS-COASTER-01");
        coaster.setMake("Toyota");
        coaster.setModel("Coaster");
        coaster.setFuelType("Diesel");
        coaster.setEngineDetails("Inline 6-cylinder, 4,164 cc");
        coaster.setEnginePower("96 kW (130 HP) at 3,800 rpm");
        coaster.setEngineTorque("285 N.m at 2,000-2,700 rpm");
        coaster.setTransmission("Manual");
        coaster.setFuelTankCapacity("95 L");
        coaster.setSeatingCapacity("30");
        coaster.setOperationalStatus("In Service");
        coaster.setInformationSource(
                "Manufacturer reference (Toyota Cameroon/CAMI), not yet verified on the actual bus");
        buses.add(coaster);

        System.out.println("Loaded " + buses.size() + " preloaded bus record(s).");
    }

    /**
     * Option 1: adds a bus's trechnical details to the registry.
     *
     * @param bus the Bus object to register
     */
    public void addBus(Bus bus) {
        if (findBus(bus.getBusId()) != null) {
            System.out.println("Error: A record for bus ID '" + bus.getBusId() + "' already exists.");
            return;
        }
        buses.add(bus);
        System.out.println("Technical information saved successfully.");
    }

    /**
     * Finds a bus by its ID (case-insensitive).
     *
     * @param busId the bus ID provided by Group 1
     * @return the matching Bus object, or null if it does not exist
     */
    public Bus findBus(String busId) {
        for (Bus bus : buses) {
            if (bus.getBusId().equalsIgnoreCase(busId.trim())) {
                return bus;
            }
        }
        return null;
    }

    /**
     * Options 2 &amp; 3: find and display the technical record for a specific bus.
     *
     * @param busId the ID of the bus to display
     */
    public void searchBus(String busId) {
        Bus found = findBus(busId);
        if (found == null) {
            System.out.println("No record found for bus ID: " + busId);
        } else {
            found.displayDetails();
        }
    }

    /**
     * Option 4: updates the verified technical specifications of an existing bus.
     */
    public void updateTechnicalDetails(String busId, String fuelType, String engineDetails, String enginePower, String fuelConsumption, String infoSource, String verificationDate) {
        Bus bus = findBus(busId);
        if (bus == null) {
            System.out.println("No record found for bus ID: " + busId);
            return;
        }
        bus.setFuelType(fuelType);
        bus.setEngineDetails(engineDetails);
        bus.setEnginePower(enginePower);
        bus.setFuelConsumption(fuelConsumption);
        bus.setInformationSource(infoSource);
        bus.setVerificationDate(verificationDate);
        System.out.println("Technical information updated successfully.");
    }

    /**
     * Option 5: updates a bus's operational status and records the actual reason.
     */
    public void updateOperationalStatus(String busId, String newStatus, String reason,
                                        String infoSource, String verificationDate) {
        Bus bus = findBus(busId);
        if (bus == null) {
            System.out.println("No record found for bus ID: " + busId);
            return;
        }
        bus.setOperationalStatus(newStatus);
        bus.setInformationSource(infoSource);
        bus.setVerificationDate(verificationDate);
        if (newStatus.equals("In Service")) {
            bus.setReasonForUnavailability("");
        } else {
            bus.setReasonForUnavailability(reason);
        }
        System.out.println("Operational status updated successfully.");
    }

    /**
     * Option 6: records a new maintenance or repair service.
     */
    public void recordMaintenance(MaintenanceRecord record) {
        if (findBus(record.getBusId()) == null) {
            System.out.println("No record found for bus ID: " + record.getBusId()
                    + " — add its technical details first.");
            return;
        }
        maintenanceRecords.add(record);
        System.out.println("Maintenance information saved successfully.");
    }

    /**
     * Option 7: displays the complete maintenance history for one bus.
     */
    public void viewMaintenanceHistory(String busId) {
        if (findBus(busId) == null) {
            System.out.println("No record found for bus ID: " + busId);
            return;
        }
        boolean found = false;
        for (MaintenanceRecord record : maintenanceRecords) {
            if (record.getBusId().equalsIgnoreCase(busId.trim())) {
                record.displayDetails();
                found = true;
            }
        }
        if (!found) {
            System.out.println("No maintenance records found for bus ID: " + busId);
        }
    }

    /**
     * Option 8: displays the complete list of registered buses.
     */
    public void viewAllBuses() {
        if (buses.isEmpty()) {
            System.out.println("No buses have been recorded yet.");
            return;
        }
        for (Bus bus : buses) {
            bus.displayDetails();
        }
    }

    /**
     * Option 9: displays all maintenance records in the system.
     */
    public void viewAllMaintenanceRecords() {
        if (maintenanceRecords.isEmpty()) {
            System.out.println("No maintenance records have been recorded yet.");
            return;
        }
        for (MaintenanceRecord record : maintenanceRecords) {
            record.displayDetails();
        }
    }
}
