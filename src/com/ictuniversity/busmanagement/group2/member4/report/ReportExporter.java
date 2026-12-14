package com.ictuniversity.busmanagement.group2.report;

import com.ictuniversity.busmanagement.group2.domain.Bus;
import com.ictuniversity.busmanagement.group2.domain.MaintenanceRecord;
import java.nio.file.Path;
import java.util.List;

/** Export boundary for bus and maintenance reports. */
public interface ReportExporter {
    /**
     * Exports all fields of the given buses to the destination file.
     *
     * @param buses list of buses to export
     * @param destination output file path
     * @return path to the written file
     * @throws Exception if writing fails
     */
    Path exportBuses(List<Bus> buses, Path destination) throws Exception;

    /**
     * Exports all fields of the given maintenance records to the destination file.
     *
     * @param records list of maintenance records to export
     * @param destination output file path
     * @return path to the written file
     * @throws Exception if writing fails
     */
    Path exportMaintenance(List<MaintenanceRecord> records, Path destination) throws Exception;

    /**
     * Exports selected fields of the given buses to the destination file.
     *
     * @param buses list of buses to export
     * @param destination output file path
     * @param fields ordered list of field names to export
     * @return path to the written file
     * @throws Exception if writing fails
     */
    Path exportBuses(List<Bus> buses, Path destination, List<String> fields) throws Exception;

    /**
     * Exports selected fields of the given maintenance records to the destination file.
     *
     * @param records list of maintenance records to export
     * @param destination output file path
     * @param fields ordered list of field names to export
     * @return path to the written file
     * @throws Exception if writing fails
     */
    Path exportMaintenance(List<MaintenanceRecord> records, Path destination, List<String> fields) throws Exception;
}
