package com.ictuniversity.busmanagement.group2.report;

import com.ictuniversity.busmanagement.group2.domain.Bus;
import com.ictuniversity.busmanagement.group2.domain.MaintenanceRecord;
import java.nio.file.Path;
import java.util.List;

/** Generates text summaries and delegates CSV export to an exporter. */
public class ReportService {
    private final ReportExporter exporter;

    /** Creates a {@link ReportService} using the default {@link CsvExporter}. */
    public ReportService() {
        this.exporter = new CsvExporter();
    }

    /**
     * Creates a {@link ReportService} with the specified {@link ReportExporter}.
     *
     * @param exporter exporter implementation to use
     */
    public ReportService(ReportExporter exporter) {
        if (exporter == null) throw new IllegalArgumentException("Exporter is required.");
        this.exporter = exporter;
    }

    /**
     * Generates a formatted text summary report for the given buses.
     *
     * @param buses list of buses to include
     * @return formatted report string
     */
    public String generateBusReport(List<Bus> buses) {
        StringBuilder report = new StringBuilder();
        report.append("ICT UNIVERSITY BUS MANAGEMENT SYSTEM\n");
        report.append("GROUP 2: BUS TECHNICAL AND OPERATIONAL REPORT\n");
        report.append("==================================================\n\n");
        if (buses == null || buses.isEmpty()) {
            report.append("No buses have been recorded.\n");
            return report.toString();
        }
        for (Bus bus : buses) {
            report.append("Bus ID: ").append(value(bus.getBusId())).append('\n');
            report.append("Make: ").append(value(bus.getMake())).append('\n');
            report.append("Model: ").append(value(bus.getModel())).append('\n');
            report.append("Status: ").append(value(bus.getOperationalStatus())).append('\n');
            report.append("Reason: ").append(value(bus.getReasonForUnavailability())).append('\n');
            report.append("Fuel Type: ").append(value(bus.getFuelType())).append('\n');
            report.append("Engine: ").append(value(bus.getEngineDetails())).append('\n');
            report.append("--------------------------------------------------\n");
        }
        return report.toString();
    }

    /**
     * Generates a formatted text summary report for the given maintenance records.
     *
     * @param records list of maintenance records to include
     * @return formatted report string
     */
    public String generateMaintenanceReport(List<MaintenanceRecord> records) {
        StringBuilder report = new StringBuilder();
        report.append("ICT UNIVERSITY MAINTENANCE HISTORY REPORT\n");
        report.append("==================================================\n\n");
        if (records == null || records.isEmpty()) {
            report.append("No maintenance records have been recorded.\n");
            return report.toString();
        }
        for (MaintenanceRecord record : records) {
            report.append("Bus ID: ").append(value(record.getBusId())).append('\n');
            report.append("Date: ").append(value(record.getMaintenanceDate())).append('\n');
            report.append("Type: ").append(value(record.getMaintenanceType())).append('\n');
            report.append("Description: ").append(value(record.getRepairDescription())).append('\n');
            report.append("Parts: ").append(value(record.getPartsReplaced())).append('\n');
            report.append("Downtime: ").append(value(record.getDowntime())).append('\n');
            report.append("Source: ").append(value(record.getInformationSource())).append('\n');
            report.append("--------------------------------------------------\n");
        }
        return report.toString();
    }

    /**
     * Exports all fields of the given buses to the destination file.
     *
     * @param buses list of buses to export
     * @param destination output file path
     * @return path to the written file
     * @throws Exception if writing fails
     */
    public Path exportBuses(List<Bus> buses, Path destination) throws Exception {
        return exporter.exportBuses(buses, destination);
    }

    /**
     * Exports all fields of the given maintenance records to the destination file.
     *
     * @param records list of maintenance records to export
     * @param destination output file path
     * @return path to the written file
     * @throws Exception if writing fails
     */
    public Path exportMaintenance(List<MaintenanceRecord> records, Path destination) throws Exception {
        return exporter.exportMaintenance(records, destination);
    }

    /**
     * Exports selected fields of the given buses to the destination file.
     *
     * @param buses list of buses to export
     * @param destination output file path
     * @param fields ordered list of field names to export
     * @return path to the written file
     * @throws Exception if writing fails
     */
    public Path exportBuses(List<Bus> buses, Path destination, List<String> fields) throws Exception {
        return exporter.exportBuses(buses, destination, fields);
    }

    /**
     * Exports selected fields of the given maintenance records to the destination file.
     *
     * @param records list of maintenance records to export
     * @param destination output file path
     * @param fields ordered list of field names to export
     * @return path to the written file
     * @throws Exception if writing fails
     */
    public Path exportMaintenance(List<MaintenanceRecord> records, Path destination, List<String> fields) throws Exception {
        return exporter.exportMaintenance(records, destination, fields);
    }

    private String value(String value) {
        return value == null || value.trim().isEmpty() ? "Pending confirmation" : value.trim();
    }
}
