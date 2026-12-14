package com.ictuniversity.busmanagement.group2.repository;

import com.ictuniversity.busmanagement.group2.domain.Bus;
import com.ictuniversity.busmanagement.group2.domain.MaintenanceRecord;
import java.util.List;

/**
 * Persistence boundary for loading and saving serialized bus and maintenance data.
 * Implementations may use JSON files or in-memory storage for testing.
 */
public interface DataStore {
    /**
     * Loads all buses from storage.
     *
     * @return list of loaded buses
     * @throws Exception if loading fails
     */
    List<Bus> loadBuses() throws Exception;

    /**
     * Saves all buses to storage.
     *
     * @param buses list of buses to persist
     * @throws Exception if saving fails
     */
    void saveBuses(List<Bus> buses) throws Exception;

    /**
     * Loads all maintenance records from storage.
     *
     * @return list of loaded maintenance records
     * @throws Exception if loading fails
     */
    List<MaintenanceRecord> loadMaintenanceRecords() throws Exception;

    /**
     * Saves all maintenance records to storage.
     *
     * @param records list of maintenance records to persist
     * @throws Exception if saving fails
     */
    void saveMaintenanceRecords(List<MaintenanceRecord> records) throws Exception;
}
