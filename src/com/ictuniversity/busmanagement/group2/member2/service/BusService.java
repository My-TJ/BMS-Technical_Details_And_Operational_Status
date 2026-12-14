package com.ictuniversity.busmanagement.group2.service;

import com.ictuniversity.busmanagement.group2.domain.Bus;
import com.ictuniversity.busmanagement.group2.domain.MaintenanceRecord;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Coordinates bus and maintenance operations without console output. */
public class BusService {
    private final List<Bus> buses = new ArrayList<>();
    private final List<MaintenanceRecord> maintenanceRecords = new ArrayList<>();

    public void loadPreloadedBuses() {
        if (!buses.isEmpty()) {
            return;
        }

        Bus yutong = new Bus("BUS-YUTONG-01");
        yutong.setMake("Yutong");
        yutong.setOperationalStatus("In Service");
        buses.add(yutong);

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
    }

    public OperationResult addBus(Bus bus) {
        if (bus == null || bus.getBusId() == null || bus.getBusId().trim().isEmpty()) {
            return OperationResult.failure("Bus ID is required.");
        }
        if (findBus(bus.getBusId()) != null) {
            return OperationResult.failure("A record for bus ID '" + bus.getBusId() + "' already exists.");
        }
        buses.add(bus);
        return OperationResult.success("Technical information saved successfully.");
    }

    public Bus findBus(String busId) {
        if (busId == null) {
            return null;
        }
        String normalized = busId.trim();
        for (Bus bus : buses) {
            if (bus.getBusId().equalsIgnoreCase(normalized)) {
                return bus;
            }
        }
        return null;
    }

    public OperationResult updateTechnicalDetails(String busId, String fuelType,
            String engineDetails, String enginePower, String fuelConsumption,
            String infoSource, String verificationDate) {
        Bus bus = findBus(busId);
        if (bus == null) {
            return OperationResult.failure("No record found for bus ID: " + busId);
        }
        bus.setFuelType(fuelType);
        bus.setEngineDetails(engineDetails);
        bus.setEnginePower(enginePower);
        bus.setFuelConsumption(fuelConsumption);
        bus.setInformationSource(infoSource);
        bus.setVerificationDate(verificationDate);
        return OperationResult.success("Technical information updated successfully.");
    }

    public OperationResult updateOperationalStatus(String busId, String newStatus,
            String reason, String infoSource, String verificationDate) {
        Bus bus = findBus(busId);
        if (bus == null) {
            return OperationResult.failure("No record found for bus ID: " + busId);
        }

        bus.setOperationalStatus(newStatus);
        bus.setInformationSource(infoSource);
        bus.setVerificationDate(verificationDate);
        bus.setReasonForUnavailability(
                "In Service".equalsIgnoreCase(newStatus) ? "" : reason);
        return OperationResult.success("Operational status updated successfully.");
    }

    public OperationResult recordMaintenance(MaintenanceRecord record) {
        if (record == null) {
            return OperationResult.failure("Maintenance record is required.");
        }
        if (findBus(record.getBusId()) == null) {
            return OperationResult.failure("No record found for bus ID: " + record.getBusId()
                    + " — add its technical details first.");
        }
        maintenanceRecords.add(record);
        return OperationResult.success("Maintenance information saved successfully.");
    }

    public List<Bus> getAllBuses() {
        List<Bus> sorted = new ArrayList<>(buses);
        Collections.sort(sorted, (left, right) ->
                left.getBusId().compareToIgnoreCase(right.getBusId()));
        return Collections.unmodifiableList(sorted);
    }

    public List<MaintenanceRecord> getMaintenanceHistory(String busId) {
        List<MaintenanceRecord> history = new ArrayList<>();
        if (busId == null) {
            return Collections.unmodifiableList(history);
        }
        for (MaintenanceRecord record : maintenanceRecords) {
            if (record.getBusId().equalsIgnoreCase(busId.trim())) {
                history.add(record);
            }
        }
        return Collections.unmodifiableList(history);
    }

    public List<MaintenanceRecord> getAllMaintenanceRecords() {
        return Collections.unmodifiableList(new ArrayList<>(maintenanceRecords));
    }

    public int getBusCount() {
        return buses.size();
    }
}
