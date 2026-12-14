package com.ictuniversity.busmanagement.group2.service;

import com.ictuniversity.busmanagement.group2.domain.MaintenanceRecord;

/**
 * Member 2 scaffold: maintenance record creation, updates, deletion, and history operations.
 */
public class MaintenanceService {
    // TODO [Member 2]: validate that records reference an existing bus.

    /** Validates maintenance record inputs before registry operations. */
    public OperationResult validate(MaintenanceRecord record) {
        if (record == null) {
            return OperationResult.failure("Maintenance record is required.");
        }
        if (record.getBusId().isEmpty()) {
            return OperationResult.failure("Bus ID is required.");
        }
        if (record.getMaintenanceDate() == null || record.getMaintenanceDate().trim().isEmpty()) {
            return OperationResult.failure("Maintenance date is required.");
        }
        if (record.getMaintenanceType() == null || record.getMaintenanceType().trim().isEmpty()) {
            return OperationResult.failure("Maintenance type is required.");
        }
        if (record.getRepairDescription() == null || record.getRepairDescription().trim().isEmpty()) {
            return OperationResult.failure("Repair description is required.");
        }
        return OperationResult.success("Maintenance record is valid.");
    }
}
