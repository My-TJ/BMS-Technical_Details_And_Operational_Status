package com.ictuniversity.busmanagement.group2.service;

import com.ictuniversity.busmanagement.group2.domain.Bus;
import com.ictuniversity.busmanagement.group2.domain.MaintenanceRecord;
import com.ictuniversity.busmanagement.group2.repository.BusRepository;
import com.ictuniversity.busmanagement.group2.repository.MaintenanceRepository;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/** Provides keyword search, field filtering, and sorting for buses and maintenance records. */
public class BusQueryService {
    private final BusRepository busRepository;
    private final MaintenanceRepository maintenanceRepository;

    /**
     * Creates a {@link BusQueryService} backed by the given repositories.
     *
     * @param busRepository repository for bus records
     * @param maintenanceRepository repository for maintenance records
     */
    public BusQueryService(BusRepository busRepository, MaintenanceRepository maintenanceRepository) {
        this.busRepository = busRepository;
        this.maintenanceRepository = maintenanceRepository;
    }


    /**
     * Searches buses by space-separated keywords across all bus fields.
     *
     * @param query search query string
     * @return list of matching buses
     */
    public List<Bus> searchBuses(String query) {
        if (query == null || query.trim().isEmpty()) return busRepository.findAll();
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
        if (query == null || query.trim().isEmpty()) return maintenanceRepository.findAllMaintenanceRecords();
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
    private boolean contains(String field, String needle) {
        return field != null && field.toLowerCase().contains(needle);
    }
}
