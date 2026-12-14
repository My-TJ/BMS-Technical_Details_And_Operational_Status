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

    /** Creates a {@link BusService} backed by the default {@link JsonDataStore}. */
    public BusService() {
        JsonDataStore dataStore = new JsonDataStore();
        this.busRepository = dataStore;
        this.maintenanceRepository = dataStore;
        loadFromRepositories();
    }

    /**
     * Creates a {@link BusService} with explicit bus and maintenance repositories.
     *
     * @param busRepository repository for bus records
     * @param maintenanceRepository repository for maintenance records
     */
    public BusService(BusRepository busRepository,
                      MaintenanceRepository maintenanceRepository) {
        this.busRepository = busRepository;
        this.maintenanceRepository = maintenanceRepository;
    }

    /** Populates sample preloaded buses if the bus repository is currently empty. */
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

    /**
     * Validates and adds a new bus to the repository.
     *
     * @param bus bus to add
     * @return {@link OperationResult} indicating success or failure
     */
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

    /**
     * Finds a bus by its unique identifier.
     *
     * @param busId bus identifier
     * @return matching {@link Bus}, or {@code null} if not found
     */
    public Bus findBus(String busId) {
        return busRepository.findById(busId);
    }

    /**
     * Updates technical details for an existing bus.
     *
     * @param busId bus identifier
     * @param fuelType fuel type
     * @param engineDetails engine details
     * @param enginePower engine power rating
     * @param fuelConsumption fuel consumption rate
     * @param infoSource information source
     * @param verificationDate verification date
     * @return {@link OperationResult} indicating success or failure
     */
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

    /** Persists a full technical/profile update for an existing bus. */
    /**
     * Persists an updated bus record.
     *
     * @param bus updated bus
     * @return {@link OperationResult} indicating success or failure
     */
    public OperationResult saveUpdatedBus(Bus bus) {
        if (bus == null || findBus(bus.getBusId()) == null) {
            return OperationResult.failure("No record found for bus ID: " + (bus == null ? "" : bus.getBusId()));
        }
        try {
            bus.validate();
        } catch (IllegalArgumentException exception) {
            return OperationResult.failure(exception.getMessage());
        }
        if (!busRepository.save(bus)) {
            return OperationResult.failure("The bus record could not be updated.");
        }
        OperationResult persistence = persistBuses();
        return persistence.isSuccessful()
                ? OperationResult.success("Bus details updated successfully.")
                : persistence;
    }

    /** Applies a parsed external file import using the requested conflict mode. */
    /**
     * Imports buses and maintenance records from a parsed {@link DataImportService.ImportPreview}.
     *
     * @param preview parsed import preview
     * @param mode import conflict-handling mode
     * @return {@link DataImportService.ImportSummary} with counts of added, updated, and skipped records
     */
    public DataImportService.ImportSummary importData(
            DataImportService.ImportPreview preview,
            DataImportService.ImportMode mode) {
        if (preview == null || mode == null) {
            throw new IllegalArgumentException("Import preview and mode are required.");
        }

        if (mode == DataImportService.ImportMode.REPLACE) {
            List<Bus> existingBuses = new ArrayList<>(busRepository.findAll());
            for (Bus bus : existingBuses) {
                busRepository.deleteById(bus.getBusId());
            }
        }

        int busesAdded = 0;
        int busesUpdated = 0;
        int busesSkipped = 0;
        int stubBusesCreated = 0;
        int maintenanceAdded = 0;
        int maintenanceSkipped = 0;

        for (Bus imported : preview.getBuses()) {
            Bus existing = findBus(imported.getBusId());
            if (existing == null) {
                busRepository.save(imported);
                busesAdded++;
            } else if (mode == DataImportService.ImportMode.MERGE) {
                mergeBusFields(existing, imported);
                busRepository.save(existing);
                busesUpdated++;
            } else {
                busesSkipped++;
            }
        }

        for (MaintenanceRecord record : preview.getMaintenanceRecords()) {
            if (findBus(record.getBusId()) == null) {
                Bus stub = new Bus(record.getBusId());
                stub.setOperationalStatus("In Service");
                stub.setInformationSource("Auto-created from maintenance import");
                busRepository.save(stub);
                stubBusesCreated++;
            }
            if (isDuplicateMaintenance(record)) {
                maintenanceSkipped++;
            } else if (maintenanceRepository.saveMaintenanceRecord(record)) {
                maintenanceAdded++;
            } else {
                maintenanceSkipped++;
            }
        }

        OperationResult persistence = persistBuses();
        if (!persistence.isSuccessful()) {
            throw new IllegalStateException(persistence.getMessage());
        }

        return new DataImportService.ImportSummary(
                busesAdded, busesUpdated, busesSkipped, stubBusesCreated, maintenanceAdded, maintenanceSkipped);
    }

    private void mergeBusFields(Bus target, Bus source) {
        if (hasText(source.getMake())) target.setMake(source.getMake());
        if (hasText(source.getModel())) target.setModel(source.getModel());
        if (hasText(source.getYear())) target.setYear(source.getYear());
        if (hasText(source.getFuelType())) target.setFuelType(source.getFuelType());
        if (hasText(source.getEngineDetails())) target.setEngineDetails(source.getEngineDetails());
        if (hasText(source.getEnginePower())) target.setEnginePower(source.getEnginePower());
        if (hasText(source.getEngineTorque())) target.setEngineTorque(source.getEngineTorque());
        if (hasText(source.getTransmission())) target.setTransmission(source.getTransmission());
        if (hasText(source.getFuelTankCapacity())) target.setFuelTankCapacity(source.getFuelTankCapacity());
        if (hasText(source.getFuelConsumption())) target.setFuelConsumption(source.getFuelConsumption());
        if (hasText(source.getSeatingCapacity())) target.setSeatingCapacity(source.getSeatingCapacity());
        if (hasText(source.getInformationSource())) target.setInformationSource(source.getInformationSource());
        if (hasText(source.getVerificationDate())) target.setVerificationDate(source.getVerificationDate());
        if (hasText(source.getOperationalStatus())) {
            target.setOperationalStatus(source.getOperationalStatus());
            if ("In Service".equalsIgnoreCase(source.getOperationalStatus())) {
                target.setReasonForUnavailability("");
            } else if (hasText(source.getReasonForUnavailability())) {
                target.setReasonForUnavailability(source.getReasonForUnavailability());
            }
        }
    }

    private boolean isDuplicateMaintenance(MaintenanceRecord candidate) {
        for (MaintenanceRecord existing : maintenanceRepository.findMaintenanceByBusId(candidate.getBusId())) {
            if (safeEqualsIgnoreCase(existing.getMaintenanceDate(), candidate.getMaintenanceDate())
                    && safeEqualsIgnoreCase(existing.getMaintenanceType(), candidate.getMaintenanceType())
                    && safeEqualsIgnoreCase(existing.getRepairDescription(), candidate.getRepairDescription())) {
                return true;
            }
        }
        return false;
    }

    private boolean safeEqualsIgnoreCase(String a, String b) {
        String left = a == null ? "" : a.trim();
        String right = b == null ? "" : b.trim();
        return left.equalsIgnoreCase(right);
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }

    /**
     * Updates the operational status and unavailability reason of a bus.
     *
     * @param busId bus identifier
     * @param newStatus new operational status display name
     * @param reason reason for unavailability (required when not "In Service")
     * @param infoSource information source
     * @param verificationDate verification date
     * @return {@link OperationResult} indicating success or failure
     */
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

    /**
     * Deletes a bus and its associated maintenance records.
     *
     * @param busId bus identifier
     * @return {@link OperationResult} indicating success or failure
     */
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

    /**
     * Records a new maintenance entry for an existing bus.
     *
     * @param record maintenance record to add
     * @return {@link OperationResult} indicating success or failure
     */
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

    /**
     * Updates an existing maintenance record.
     *
     * @param oldRecord existing maintenance record to replace
     * @param newRecord new maintenance record data
     * @return {@link OperationResult} indicating success or failure
     */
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

    /**
     * Deletes all maintenance records for a given bus.
     *
     * @param busId bus identifier
     * @return {@link OperationResult} indicating success or failure
     */
    public OperationResult deleteMaintenance(String busId) {
        if (!maintenanceRepository.deleteMaintenanceByBusId(busId)) {
            return OperationResult.failure("No maintenance records found for bus ID: " + busId);
        }
        return persistMaintenance();
    }

    /**
     * Searches buses by space-separated keywords across all bus fields.
     *
     * @param query search query string
     * @return list of matching buses
     */
    public List<Bus> searchBuses(String query) {
        if (query == null || query.trim().isEmpty()) return getAllBuses();
        String[] tokens = query.trim().toLowerCase().split("\\s+");
        List<Bus> matches = new ArrayList<>();
        for (Bus bus : busRepository.findAll()) {
            if (matchesAllTokens(tokens,
                    bus.getBusId(), bus.getMake(), bus.getModel(), bus.getYear(),
                    bus.getFuelType(), bus.getEngineDetails(), bus.getEnginePower(),
                    bus.getEngineTorque(), bus.getTransmission(), bus.getFuelTankCapacity(),
                    bus.getFuelConsumption(), bus.getSeatingCapacity(), bus.getOperationalStatus(),
                    bus.getReasonForUnavailability(), bus.getInformationSource(),
                    bus.getVerificationDate())) {
                matches.add(bus);
            }
        }
        return Collections.unmodifiableList(matches);
    }

    /**
     * Searches maintenance records by space-separated keywords across all fields.
     *
     * @param query search query string
     * @return list of matching maintenance records
     */
    public List<MaintenanceRecord> searchMaintenance(String query) {
        if (query == null || query.trim().isEmpty()) return getAllMaintenanceRecords();
        String[] tokens = query.trim().toLowerCase().split("\\s+");
        List<MaintenanceRecord> matches = new ArrayList<>();
        for (MaintenanceRecord record : maintenanceRepository.findAllMaintenanceRecords()) {
            if (matchesAllTokens(tokens,
                    record.getBusId(), record.getMaintenanceDate(), record.getMaintenanceType(),
                    record.getRepairDescription(), record.getPartsReplaced(),
                    record.getDowntime(), record.getInformationSource())) {
                matches.add(record);
            }
        }
        return Collections.unmodifiableList(matches);
    }

    private boolean matchesAllTokens(String[] tokens, String... fields) {
        for (String token : tokens) {
            boolean matchedToken = false;
            for (String field : fields) {
                if (contains(field, token)) {
                    matchedToken = true;
                    break;
                }
            }
            if (!matchedToken) {
                return false;
            }
        }
        return true;
    }

    /**
     * Returns all buses in the repository.
     *
     * @return list of all buses
     */
    public List<Bus> getAllBuses() {
        List<Bus> sorted = new ArrayList<>(busRepository.findAll());
        Collections.sort(sorted, Comparator.comparing(Bus::getBusId,
                String.CASE_INSENSITIVE_ORDER));
        return Collections.unmodifiableList(sorted);
    }

    /**
     * Returns maintenance history for a specific bus.
     *
     * @param busId bus identifier
     * @return list of maintenance records for the bus
     */
    public List<MaintenanceRecord> getMaintenanceHistory(String busId) {
        List<MaintenanceRecord> history = new ArrayList<>(
                maintenanceRepository.findMaintenanceByBusId(busId));
        Collections.sort(history, (left, right) ->
                right.getMaintenanceDate().compareTo(left.getMaintenanceDate()));
        return Collections.unmodifiableList(history);
    }

    /**
     * Returns all maintenance records across all buses.
     *
     * @return list of all maintenance records
     */
    public List<MaintenanceRecord> getAllMaintenanceRecords() {
        return Collections.unmodifiableList(new ArrayList<>(
                maintenanceRepository.findAllMaintenanceRecords()));
    }

    /**
     * Returns the total number of stored buses.
     *
     * @return bus count
     */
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

    /**
     * Filters and sorts buses by the specified field and order.
     *
     * @param field field name to filter on (optional)
     * @param value filter text (optional)
     * @param sortField field name to sort by (optional)
     * @param ascending {@code true} for ascending order, {@code false} for descending
     * @return filtered and sorted list of buses
     */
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

    /**
     * Filters and sorts maintenance records by the specified field and order.
     *
     * @param field field name to filter on (optional)
     * @param value filter text (optional)
     * @param sortField field name to sort by (optional)
     * @param ascending {@code true} for ascending order, {@code false} for descending
     * @return filtered and sorted list of maintenance records
     */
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
