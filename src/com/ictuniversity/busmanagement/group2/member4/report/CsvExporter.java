package com.ictuniversity.busmanagement.group2.report;

import com.ictuniversity.busmanagement.group2.domain.Bus;
import com.ictuniversity.busmanagement.group2.domain.MaintenanceRecord;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

/** Exports bus and maintenance records to portable CSV files. */
public class CsvExporter implements ReportExporter {
    @Override
    public Path exportBuses(List<Bus> buses, Path destination) throws Exception {
        return exportBuses(buses, destination, null);
    }

    @Override
    public Path exportMaintenance(List<MaintenanceRecord> records, Path destination) throws Exception {
        return exportMaintenance(records, destination, null);
    }

    @Override
    public Path exportBuses(List<Bus> buses, Path destination, List<String> fields) throws Exception {
        List<String> selected = fields == null || fields.isEmpty()
                ? Arrays.asList("Bus ID", "Make", "Model", "Year", "Fuel Type", "Engine Details", "Engine Power",
                        "Engine Torque", "Transmission", "Fuel Tank Capacity", "Fuel Consumption", "Seating Capacity",
                        "Operational Status", "Reason", "Information Source", "Verification Date")
                : fields;

        StringBuilder csv = new StringBuilder();
        append(csv, selected.toArray(new String[0]));
        csv.append('\n');
        if (buses != null) {
            for (Bus bus : buses) {
                append(csv, busValue(bus, selected).toArray(new String[0]));
                csv.append('\n');
            }
        }
        return write(destination, csv.toString());
    }

    @Override
    public Path exportMaintenance(List<MaintenanceRecord> records, Path destination, List<String> fields) throws Exception {
        List<String> selected = fields == null || fields.isEmpty()
                ? Arrays.asList("Bus ID", "Maintenance Date", "Maintenance Type", "Repair Description",
                        "Parts Replaced", "Downtime", "Information Source")
                : fields;

        StringBuilder csv = new StringBuilder();
        append(csv, selected.toArray(new String[0]));
        csv.append('\n');
        if (records != null) {
            for (MaintenanceRecord record : records) {
                append(csv, maintenanceValue(record, selected).toArray(new String[0]));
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

    private String normalizeNumber(Number number) {
        if (number == null) return "";
        String text = number.toString();
        if (text.indexOf('.') > 0) {
            text = text.replaceAll("0+$", ""); // Remove trailing zeros
            text = text.replaceAll("\\.$", ""); // Remove decimal point if it's the last character
        }
        return text;
    }

    private String normalizeNumber(String value) {
        if (value != null && value.matches("\\d+\\.0")) {
            return value.substring(0, value.length() - 2);
        }
        return value;
    }

    private java.util.List<String> busValue(Bus bus, List<String> fields) {
        java.util.List<String> values = new java.util.ArrayList<>();
        for (String field : fields) {
            switch (field) {
                case "Bus ID": values.add(bus.getBusId()); break;
                case "Make": values.add(bus.getMake()); break;
                case "Model": values.add(bus.getModel()); break;
                case "Year": values.add(bus.getYear()); break;
                case "Fuel Type": values.add(bus.getFuelType()); break;
                case "Engine Details": values.add(bus.getEngineDetails()); break;
                case "Engine Power": values.add(bus.getEnginePower()); break;
                case "Engine Torque": values.add(bus.getEngineTorque()); break;
                case "Transmission": values.add(bus.getTransmission()); break;
                case "Fuel Tank Capacity": values.add(bus.getFuelTankCapacity()); break;
                case "Fuel Consumption": values.add(bus.getFuelConsumption()); break;
                case "Seating Capacity": values.add(normalizeNumber(bus.getSeatingCapacity())); break;
                case "Operational Status": values.add(bus.getOperationalStatus()); break;
                case "Reason": values.add(bus.getReasonForUnavailability()); break;
                case "Information Source": values.add(bus.getInformationSource()); break;
                case "Verification Date": values.add(bus.getVerificationDate()); break;
                default: values.add("");
            }
        }
        return values;
    }

    private java.util.List<String> maintenanceValue(MaintenanceRecord record, List<String> fields) {
        java.util.List<String> values = new java.util.ArrayList<>();
        for (String field : fields) {
            switch (field) {
                case "Bus ID": values.add(record.getBusId()); break;
                case "Maintenance Date": values.add(record.getMaintenanceDate()); break;
                case "Maintenance Type": values.add(record.getMaintenanceType()); break;
                case "Repair Description": values.add(record.getRepairDescription()); break;
                case "Parts Replaced": values.add(record.getPartsReplaced()); break;
                case "Downtime": values.add(record.getDowntime()); break;
                case "Information Source": values.add(record.getInformationSource()); break;
                default: values.add("");
            }
        }
        return values;
    }
}
