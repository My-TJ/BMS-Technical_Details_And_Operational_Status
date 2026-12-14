package com.ictuniversity.busmanagement.group2.report;

import com.ictuniversity.busmanagement.group2.domain.Bus;
import com.ictuniversity.busmanagement.group2.domain.MaintenanceRecord;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Exports bus and maintenance records to portable CSV files. */
public class CsvExporter implements ReportExporter {
    @Override
    public Path exportBuses(List<Bus> buses, Path destination) throws Exception {
        StringBuilder csv = new StringBuilder();
        csv.append("Bus ID,Make,Model,Year,Fuel Type,Engine Details,Engine Power,");
        csv.append("Engine Torque,Transmission,Fuel Tank Capacity,Fuel Consumption,");
        csv.append("Seating Capacity,Operational Status,Reason,Information Source,Verification Date\n");

        if (buses != null) {
            for (Bus bus : buses) {
                append(csv,
                        bus.getBusId(), bus.getMake(), bus.getModel(), bus.getYear(),
                        bus.getFuelType(), bus.getEngineDetails(), bus.getEnginePower(),
                        bus.getEngineTorque(), bus.getTransmission(),
                        bus.getFuelTankCapacity(), bus.getFuelConsumption(),
                        bus.getSeatingCapacity(), bus.getOperationalStatus(),
                        bus.getReasonForUnavailability(), bus.getInformationSource(),
                        bus.getVerificationDate());
                csv.append('\n');
            }
        }
        return write(destination, csv.toString());
    }

    @Override
    public Path exportMaintenance(List<MaintenanceRecord> records, Path destination) throws Exception {
        StringBuilder csv = new StringBuilder();
        csv.append("Bus ID,Maintenance Date,Maintenance Type,Repair Description,");
        csv.append("Parts Replaced,Downtime,Information Source\n");

        if (records != null) {
            for (MaintenanceRecord record : records) {
                append(csv,
                        record.getBusId(), record.getMaintenanceDate(),
                        record.getMaintenanceType(), record.getRepairDescription(),
                        record.getPartsReplaced(), record.getDowntime(),
                        record.getInformationSource());
                csv.append('\n');
            }
        }
        return write(destination, csv.toString());
    }

    private Path write(Path destination, String content) throws Exception {
        if (destination == null) throw new IllegalArgumentException("CSV destination is required.");
        Path parent = destination.toAbsolutePath().normalize().getParent();
        if (parent != null) Files.createDirectories(parent);
        Files.write(destination, content.getBytes(StandardCharsets.UTF_8));
        return destination.toAbsolutePath().normalize();
    }

    private void append(StringBuilder csv, String... values) {
        for (int i = 0; i < values.length; i++) {
            if (i > 0) csv.append(',');
            csv.append(csvValue(values[i]));
        }
    }

    private String csvValue(String value) {
        if (value == null) return "";
        String escaped = value.replace("\"", "\"\"");
        if (escaped.contains(",") || escaped.contains("\"")
                || escaped.contains("\n") || escaped.contains("\r")) {
            return "\"" + escaped + "\"";
        }
        return escaped;
    }
}
