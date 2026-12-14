package com.ictuniversity.busmanagement.group2.repository;

import com.ictuniversity.busmanagement.group2.domain.MaintenanceRecord;
import java.util.List;

/**
 * Member 1 scaffold: repository contract for maintenance records and history queries.
 */
public interface MaintenanceRepository {
    /** Repository operations for maintenance history. */
    List<MaintenanceRecord> findAllMaintenanceRecords();
    List<MaintenanceRecord> findMaintenanceByBusId(String busId);
    boolean saveMaintenanceRecord(MaintenanceRecord record);
    boolean deleteMaintenanceByBusId(String busId);
}
