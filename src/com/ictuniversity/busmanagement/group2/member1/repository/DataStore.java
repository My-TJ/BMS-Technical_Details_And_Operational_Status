package com.ictuniversity.busmanagement.group2.repository;

import com.ictuniversity.busmanagement.group2.domain.Bus;
import com.ictuniversity.busmanagement.group2.domain.MaintenanceRecord;
import java.util.List;

/**
 * Member 1 scaffold: persistence boundary for loading and saving serialized application data.
 * This is an interface so JSON and test implementations can replace one another.
 */
/** Persistence boundary for bus and maintenance data. */
public interface DataStore {
    List<Bus> loadBuses() throws Exception;
    void saveBuses(List<Bus> buses) throws Exception;
    List<MaintenanceRecord> loadMaintenanceRecords() throws Exception;
    void saveMaintenanceRecords(List<MaintenanceRecord> records) throws Exception;
}
