package com.ictuniversity.busmanagement.group2.report;

import com.ictuniversity.busmanagement.group2.domain.Bus;
import com.ictuniversity.busmanagement.group2.domain.MaintenanceRecord;
import java.nio.file.Path;
import java.util.List;

/** Export boundary for bus and maintenance reports. */
public interface ReportExporter {
    Path exportBuses(List<Bus> buses, Path destination) throws Exception;
    Path exportMaintenance(List<MaintenanceRecord> records, Path destination) throws Exception;
    Path exportBuses(List<Bus> buses, Path destination, List<String> fields) throws Exception;
    Path exportMaintenance(List<MaintenanceRecord> records, Path destination, List<String> fields) throws Exception;
}
