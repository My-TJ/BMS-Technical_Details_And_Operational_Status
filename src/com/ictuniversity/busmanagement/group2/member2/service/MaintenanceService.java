package com.ictuniversity.busmanagement.group2.service;

import com.ictuniversity.busmanagement.group2.domain.MaintenanceRecord;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Validates and organizes maintenance records. */
public class MaintenanceService {
    private final List<MaintenanceRecord> records;

    public MaintenanceService() {
        this.records = new ArrayList<>();
    }

    public ValidationResult validate(MaintenanceRecord record) {
        Map<String, String> errors = new LinkedHashMap<>();
        if (record == null) {
            errors.put("record", "Maintenance record is required.");
            return ValidationResult.invalid(errors);
        }
        if (record.getBusId() == null || record.getBusId().trim().isEmpty()) {
            errors.put("busId", "Bus ID is required.");
        }
        if (record.getMaintenanceDate() == null || record.getMaintenanceDate().trim().isEmpty()) {
            errors.put("maintenanceDate", "Maintenance date is required.");
        } else if (!isValidDate(record.getMaintenanceDate())) {
            errors.put("maintenanceDate", "Use a valid DD/MM/YYYY date.");
        }
        if (record.getMaintenanceType() == null || record.getMaintenanceType().trim().isEmpty()) {
            errors.put("maintenanceType", "Maintenance type is required.");
        }
        if (record.getRepairDescription() == null || record.getRepairDescription().trim().isEmpty()) {
            errors.put("repairDescription", "Repair description is required.");
        }
        return errors.isEmpty() ? ValidationResult.valid() : ValidationResult.invalid(errors);
    }

    public OperationResult validateForOperation(MaintenanceRecord record) {
        ValidationResult result = validate(record);
        return result.isValid()
                ? OperationResult.success("Maintenance record is valid.")
                : OperationResult.failure(result.getCombinedMessage());
    }

    /** Kept for compatibility with the existing console flow. */
    public OperationResult validate(MaintenanceRecord record, boolean compatibility) {
        return validateForOperation(record);
    }

    public void replaceAll(List<MaintenanceRecord> maintenanceRecords) {
        records.clear();
        if (maintenanceRecords != null) records.addAll(maintenanceRecords);
    }

    public OperationResult add(MaintenanceRecord record) {
        OperationResult result = validateForOperation(record);
        if (!result.isSuccessful()) return result;
        records.add(record);
        return OperationResult.success("Maintenance record added successfully.");
    }

    public OperationResult delete(String busId) {
        if (busId == null || busId.trim().isEmpty()) {
            return OperationResult.failure("Bus ID is required.");
        }
        boolean removed = records.removeIf(record ->
                record.getBusId().equalsIgnoreCase(busId.trim()));
        return removed
                ? OperationResult.success("Maintenance history deleted successfully.")
                : OperationResult.failure("No maintenance records found for bus ID: " + busId);
    }

    public List<MaintenanceRecord> getHistory(String busId) {
        List<MaintenanceRecord> history = new ArrayList<>();
        if (busId == null) return Collections.unmodifiableList(history);
        for (MaintenanceRecord record : records) {
            if (record.getBusId().equalsIgnoreCase(busId.trim())) history.add(record);
        }
        Collections.sort(history, (left, right) ->
                parseDate(right.getMaintenanceDate()).compareTo(parseDate(left.getMaintenanceDate())));
        return Collections.unmodifiableList(history);
    }

    public List<MaintenanceRecord> getAllSortedByDate() {
        List<MaintenanceRecord> sorted = new ArrayList<>(records);
        Collections.sort(sorted, (left, right) ->
                parseDate(right.getMaintenanceDate()).compareTo(parseDate(left.getMaintenanceDate())));
        return Collections.unmodifiableList(sorted);
    }

    public List<MaintenanceRecord> getAll() {
        return Collections.unmodifiableList(new ArrayList<>(records));
    }

    private boolean isValidDate(String value) {
        try {
            parseDate(value);
            return true;
        } catch (RuntimeException exception) {
            return false;
        }
    }

    private LocalDate parseDate(String value) {
        try {
            return LocalDate.parse(value.trim(), DateTimeFormatter.ofPattern("dd/MM/uuuu")
                    .withResolverStyle(ResolverStyle.STRICT));
        } catch (DateTimeParseException exception) {
            return LocalDate.MIN;
        }
    }
}
