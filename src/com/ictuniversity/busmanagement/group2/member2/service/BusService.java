package com.ictuniversity.busmanagement.group2.service;

import com.ictuniversity.busmanagement.group2.domain.Bus;
import com.ictuniversity.busmanagement.group2.domain.BusStatus;
import com.ictuniversity.busmanagement.group2.domain.MaintenanceRecord;
import com.ictuniversity.busmanagement.group2.repository.BusRepository;
import com.ictuniversity.busmanagement.group2.repository.MaintenanceRepository;
import com.ictuniversity.busmanagement.group2.repository.JsonDataStore;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/** Coordinates bus and maintenance operations through Member 1 repositories. */
public class BusService {
    private final BusRepository busRepository;
    private final MaintenanceRepository maintenanceRepository;

    public BusService() {
        JsonDataStore dataStore = new JsonDataStore();
        this.busRepository = dataStore;
        this.maintenanceRepository = dataStore;
        loadFromRepositories();
    }

    public BusService(BusRepository busRepository,
                      MaintenanceRepository maintenanceRepository) {
        this.busRepository = busRepository;
        this.maintenanceRepository = maintenanceRepository;
    }

    public void loadPreloadedBuses() {
        if (busRepository.findAll().isEmpty()) {
            Bus yutong = new Bus("BUS-YUTONG-01");
            yutong.setMake("Yutong");
            yutong.setOperationalStatus("In Service");
            busRepository.save(yutong);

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
            busRepository.save(coaster);

            persistBuses();
        }
    }

    private void loadFromRepositories() {
        if (busRepository instanceof JsonDataStore) {
            try {
                ((JsonDataStore) busRepository).loadBuses();
            } catch (Exception exception) {
                // The service remains usable with an empty registry if loading fails.
            }
        }
        if (maintenanceRepository instanceof JsonDataStore) {
            try {
                ((JsonDataStore) maintenanceRepository).loadMaintenanceRecords();
            } catch (Exception exception) {
                // The console will still receive typed operation results.
            }
        }
    }

    public OperationResult addBus(Bus bus) {
        if (bus == null) return OperationResult.failure("Bus is required.");
        try {
            bus.validate();
        } catch (IllegalArgumentException exception) {
            return OperationResult.failure(exception.getMessage());
        }
        if (findBus(bus.getBusId()) != null) {
            return OperationResult.failure("A record for bus ID '" + bus.getBusId()
                    + "' already exists.");
        }
        bus.setBusId(bus.getBusId().trim());
        if (!busRepository.save(bus)) {
            return OperationResult.failure("The bus could not be saved.");
        }
        OperationResult persistence = persistBuses();
        return persistence.isSuccessful()
                ? OperationResult.success("Technical information saved successfully.")
                : persistence;
    }

    public Bus findBus(String busId) {
        return busRepository.findById(busId);
    }

    public OperationResult updateTechnicalDetails(String busId, String fuelType,
            String engineDetails, String enginePower, String fuelConsumption,
            String infoSource, String verificationDate) {
        Bus bus = findBus(busId);
        if (bus == null) {
            return OperationResult.failure("No record found for bus ID: " + busId);
        }

        bus.setFuelType(trimToNull(fuelType));
        bus.setEngineDetails(trimToNull(engineDetails));
        bus.setEnginePower(trimToNull(enginePower));
        bus.setFuelConsumption(trimToNull(fuelConsumption));
        bus.setInformationSource(trimToNull(infoSource));
        bus.setVerificationDate(trimToNull(verificationDate));

        if (!busRepository.save(bus)) {
            return OperationResult.failure("The technical details could not be updated.");
        }
        OperationResult persistence = persistBuses();
        return persistence.isSuccessful()
                ? OperationResult.success("Technical information updated successfully.")
                : persistence;
    }

    public OperationResult updateOperationalStatus(String busId, String newStatus,
            String reason, String infoSource, String verificationDate) {
        Bus bus = findBus(busId);
        if (bus == null) {
            return OperationResult.failure("No record found for bus ID: " + busId);
        }

        BusStatus status = BusStatus.fromDisplayName(newStatus);
        if (status == null) {
            return OperationResult.failure("Invalid operational status.");
        }
        if (status != BusStatus.IN_SERVICE
                && (reason == null || reason.trim().isEmpty())) {
            return OperationResult.failure("A reason is required for unavailable buses.");
        }

        bus.setOperationalStatus(status.getDisplayName());
        bus.setReasonForUnavailability(status == BusStatus.IN_SERVICE
                ? "" : reason.trim());
        bus.setInformationSource(trimToNull(infoSource));
        bus.setVerificationDate(trimToNull(verificationDate));

        try {
            bus.validate();
        } catch (IllegalArgumentException exception) {
            return OperationResult.failure(exception.getMessage());
        }
        busRepository.save(bus);
        OperationResult persistence = persistBuses();
        return persistence.isSuccessful()
                ? OperationResult.success("Operational status updated successfully.")
                : persistence;
    }

    public OperationResult deleteBus(String busId) {
        if (busId == null || busId.trim().isEmpty()) {
            return OperationResult.failure("Bus ID is required.");
        }
        if (!busRepository.deleteById(busId)) {
            return OperationResult.failure("No record found for bus ID: " + busId);
        }
        OperationResult persistence = persistBuses();
        if (!persistence.isSuccessful()) return persistence;
        return OperationResult.success("Bus record deleted successfully.");
    }

    public OperationResult recordMaintenance(MaintenanceRecord record) {
        if (record == null) return OperationResult.failure("Maintenance record is required.");
        try {
            record.validate();
        } catch (IllegalArgumentException exception) {
            return OperationResult.failure(exception.getMessage());
        }
        if (findBus(record.getBusId()) == null) {
            return OperationResult.failure("No record found for bus ID: " + record.getBusId()
                    + " — add its technical details first.");
        }
        if (!maintenanceRepository.saveMaintenanceRecord(record)) {
            return OperationResult.failure("The maintenance record could not be saved.");
        }
        return persistMaintenance();
    }

    public OperationResult updateMaintenance(MaintenanceRecord oldRecord,
                                             MaintenanceRecord newRecord) {
        if (oldRecord == null || newRecord == null) {
            return OperationResult.failure("Maintenance records are required.");
        }
        List<MaintenanceRecord> all = maintenanceRepository.findAllMaintenanceRecords();
        for (int i = 0; i < all.size(); i++) {
            MaintenanceRecord current = all.get(i);
            if (current.getBusId().equalsIgnoreCase(oldRecord.getBusId())
                    && current.getMaintenanceDate().equals(oldRecord.getMaintenanceDate())
                    && current.getRepairDescription().equals(oldRecord.getRepairDescription())) {
                maintenanceRepository.deleteMaintenanceByBusId(oldRecord.getBusId());
                for (MaintenanceRecord record : all) {
                    if (record != current) maintenanceRepository.saveMaintenanceRecord(record);
                }
                if (!maintenanceRepository.saveMaintenanceRecord(newRecord)) {
                    return OperationResult.failure("The maintenance record could not be updated.");
                }
                return persistMaintenance();
            }
        }
        return OperationResult.failure("Maintenance record was not found.");
    }

    public OperationResult deleteMaintenance(String busId) {
        if (!maintenanceRepository.deleteMaintenanceByBusId(busId)) {
            return OperationResult.failure("No maintenance records found for bus ID: " + busId);
        }
        return persistMaintenance();
    }

    public List<Bus> searchBuses(String query) {
        if (query == null || query.trim().isEmpty()) return getAllBuses();
        String normalized = query.trim().toLowerCase();
        List<Bus> matches = new ArrayList<>();
        for (Bus bus : busRepository.findAll()) {
            if (contains(bus.getBusId(), normalized)
                    || contains(bus.getMake(), normalized)
                    || contains(bus.getModel(), normalized)
                    || contains(bus.getOperationalStatus(), normalized)
                    || contains(bus.getFuelType(), normalized)) {
                matches.add(bus);
            }
        }
        return Collections.unmodifiableList(matches);
    }

    public List<Bus> getAllBuses() {
        List<Bus> sorted = new ArrayList<>(busRepository.findAll());
        Collections.sort(sorted, Comparator.comparing(Bus::getBusId,
                String.CASE_INSENSITIVE_ORDER));
        return Collections.unmodifiableList(sorted);
    }

    public List<MaintenanceRecord> getMaintenanceHistory(String busId) {
        List<MaintenanceRecord> history = new ArrayList<>(
                maintenanceRepository.findMaintenanceByBusId(busId));
        Collections.sort(history, (left, right) ->
                right.getMaintenanceDate().compareTo(left.getMaintenanceDate()));
        return Collections.unmodifiableList(history);
    }

    public List<MaintenanceRecord> getAllMaintenanceRecords() {
        return Collections.unmodifiableList(new ArrayList<>(
                maintenanceRepository.findAllMaintenanceRecords()));
    }

    public int getBusCount() {
        return busRepository.findAll().size();
    }

    private boolean contains(String value, String query) {
        return value != null && value.toLowerCase().contains(query);
    }

    private String trimToNull(String value) {
        return value == null || value.trim().isEmpty() ? null : value.trim();
    }

    private OperationResult persistBuses() {
        if (busRepository instanceof JsonDataStore) {
            try {
                ((JsonDataStore) busRepository).saveBuses(busRepository.findAll());
                return OperationResult.success("Data saved successfully.");
            } catch (Exception exception) {
                return OperationResult.failure("Could not save data: " + exception.getMessage());
            }
        }
        return OperationResult.success("Data updated successfully.");
    }

    private OperationResult persistMaintenance() {
        if (maintenanceRepository instanceof JsonDataStore) {
            try {
                ((JsonDataStore) maintenanceRepository).saveMaintenanceRecords(
                        maintenanceRepository.findAllMaintenanceRecords());
                return OperationResult.success("Maintenance information saved successfully.");
            } catch (Exception exception) {
                return OperationResult.failure("Could not save maintenance data: "
                        + exception.getMessage());
            }
        }
        return OperationResult.success("Maintenance information saved successfully.");
    }

    public List<Bus> filterAndSortBuses(String field, String value, String sortField, boolean ascending) {
        List<Bus> filtered = new ArrayList<>();
        String normalizedValue = value == null ? "" : value.trim().toLowerCase();

        for (Bus bus : busRepository.findAll()) {
            if (!normalizedValue.isEmpty()) {
                String candidate;
                if ("Make".equalsIgnoreCase(field)) candidate = bus.getMake();
                else if ("Model".equalsIgnoreCase(field)) candidate = bus.getModel();
                else if ("Fuel Type".equalsIgnoreCase(field)) candidate = bus.getFuelType();
                else if ("Operational Status".equalsIgnoreCase(field)) candidate = bus.getOperationalStatus();
                else if ("Year".equalsIgnoreCase(field)) candidate = bus.getYear();
                else candidate = bus.getBusId();

                if (candidate == null || !candidate.toLowerCase().contains(normalizedValue)) continue;
            }
            filtered.add(bus);
        }

        final String normalizedSort = sortField == null ? "Bus ID" : sortField;
        Collections.sort(filtered, (left, right) -> {
            int comparison = compareBusField(left, right, normalizedSort);
            return ascending ? comparison : -comparison;
        });
        return Collections.unmodifiableList(filtered);
    }

    private int compareBusField(Bus left, Bus right, String field) {
        return busField(left, field).compareToIgnoreCase(busField(right, field));
    }

    private String busField(Bus bus, String field) {
        if ("Make".equalsIgnoreCase(field)) return value(bus.getMake());
        if ("Model".equalsIgnoreCase(field)) return value(bus.getModel());
        if ("Fuel Type".equalsIgnoreCase(field)) return value(bus.getFuelType());
        if ("Operational Status".equalsIgnoreCase(field)) return value(bus.getOperationalStatus());
        if ("Year".equalsIgnoreCase(field)) return value(bus.getYear());
        if ("Seating Capacity".equalsIgnoreCase(field)) return value(bus.getSeatingCapacity());
        return value(bus.getBusId());
    }

    private String value(String value) {
        return value == null ? "" : value.trim();
    }

    public List<MaintenanceRecord> filterAndSortMaintenance(String field, String value,
                                                               String sortField, boolean ascending) {
        List<MaintenanceRecord> filtered = new ArrayList<>();
        String normalizedValue = value == null ? "" : value.trim().toLowerCase();

        for (MaintenanceRecord record : maintenanceRepository.findAllMaintenanceRecords()) {
            if (!normalizedValue.isEmpty()) {
                String candidate;
                if ("Maintenance Date".equalsIgnoreCase(field)) candidate = record.getMaintenanceDate();
                else if ("Maintenance Type".equalsIgnoreCase(field)) candidate = record.getMaintenanceType();
                else if ("Repair Description".equalsIgnoreCase(field)) candidate = record.getRepairDescription();
                else candidate = record.getBusId();
                if (candidate == null || !candidate.toLowerCase().contains(normalizedValue)) continue;
            }
            filtered.add(record);
        }

        final String normalizedSort = sortField == null ? "Maintenance Date" : sortField;
        Collections.sort(filtered, (left, right) -> {
            int comparison = maintenanceField(left, normalizedSort)
                    .compareToIgnoreCase(maintenanceField(right, normalizedSort));
            return ascending ? comparison : -comparison;
        });
        return Collections.unmodifiableList(filtered);
    }

    private String maintenanceField(MaintenanceRecord record, String field) {
        if ("Bus ID".equalsIgnoreCase(field)) return value(record.getBusId());
        if ("Maintenance Type".equalsIgnoreCase(field)) return value(record.getMaintenanceType());
        if ("Repair Description".equalsIgnoreCase(field)) return value(record.getRepairDescription());
        if ("Downtime".equalsIgnoreCase(field)) return value(record.getDowntime());
        return value(record.getMaintenanceDate());
    }
}
