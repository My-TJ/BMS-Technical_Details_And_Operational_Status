package com.ictuniversity.busmanagement.group2.repository;

import com.ictuniversity.busmanagement.group2.domain.MaintenanceRecord;
import java.util.List;

/**
 * Repository contract for maintenance records and history queries.
 */
public interface MaintenanceRepository {
    /**
     * Returns all stored maintenance records.
     *
     * @return list of all maintenance records
     */
    List<MaintenanceRecord> findAllMaintenanceRecords();

    /**
     * Finds all maintenance records for a specific bus.
     *
     * @param busId bus identifier
     * @return list of matching maintenance records
     */
    List<MaintenanceRecord> findMaintenanceByBusId(String busId);

    /**
     * Persists a maintenance record.
     *
     * @param record maintenance record to save
     * @return {@code true} if saved successfully
     */
    boolean saveMaintenanceRecord(MaintenanceRecord record);

    /**
     * Deletes all maintenance records associated with a bus.
     *
     * @param busId bus identifier
     * @return {@code true} if any records were deleted
     */
    boolean deleteMaintenanceByBusId(String busId);
}
