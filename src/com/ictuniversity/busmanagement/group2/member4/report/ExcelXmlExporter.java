package com.ictuniversity.busmanagement.group2.report;

import com.ictuniversity.busmanagement.group2.domain.Bus;
import com.ictuniversity.busmanagement.group2.domain.MaintenanceRecord;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Exports Excel-compatible SpreadsheetML files without external libraries. */
public class ExcelXmlExporter implements ReportExporter {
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
        List<List<String>> rows = new ArrayList<>();
        if (buses != null) {
            for (Bus bus : buses) rows.add(busValues(bus, selected));
        }
        return write(destination, "Buses", selected, rows);
    }

    @Override
    public Path exportMaintenance(List<MaintenanceRecord> records, Path destination, List<String> fields) throws Exception {
        List<String> selected = fields == null || fields.isEmpty()
                ? Arrays.asList("Bus ID", "Maintenance Date", "Maintenance Type", "Repair Description",
                        "Parts Replaced", "Downtime", "Information Source")
                : fields;
        List<List<String>> rows = new ArrayList<>();
        if (records != null) {
            for (MaintenanceRecord record : records) rows.add(maintenanceValues(record, selected));
        }
        return write(destination, "Maintenance", selected, rows);
    }

    private Path write(Path destination, String sheetName, List<String> headers,
                       List<List<String>> rows) throws Exception {
        if (destination == null) throw new IllegalArgumentException("Spreadsheet destination is required.");
        StringBuilder xml = new StringBuilder();
        xml.append("<?xml version=\"1.0\"?>\n");
        xml.append("<?mso-application progid=\"Excel.Sheet\"?>\n");
        xml.append("<Workbook xmlns=\"urn:schemas-microsoft-com:office:spreadsheet\" ");
        xml.append("xmlns:ss=\"urn:schemas-microsoft-com:office:spreadsheet\">\n");
        xml.append("<Worksheet ss:Name=\"").append(xmlText(sheetName)).append("\"><Table>\n");
        xml.append(row(headers, true));
        for (List<String> row : rows) xml.append(row(row, false));
        xml.append("</Table></Worksheet></Workbook>");

        Path parent = destination.toAbsolutePath().normalize().getParent();
        if (parent != null) Files.createDirectories(parent);
        Files.write(destination, xml.toString().getBytes(StandardCharsets.UTF_8));
        return destination.toAbsolutePath().normalize();
    }

    private String row(List<String> values, boolean header) {
        StringBuilder row = new StringBuilder("<Row>");
        for (String value : values) {
            row.append("<Cell>");
            if (header) row.append("<Data ss:Type=\"String\">")
                    .append(xmlText(value)).append("</Data>");
            else row.append("<Data ss:Type=\"String\">")
                    .append(xmlText(value)).append("</Data>");
            row.append("</Cell>");
        }
        return row.append("</Row>\n").toString();
    }

    private String xmlText(String value) {
        if (value == null) return "";
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&apos;");
    }

    private List<String> busValues(Bus bus, List<String> fields) {
        List<String> values = new ArrayList<>();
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

    private List<String> maintenanceValues(MaintenanceRecord record, List<String> fields) {
        List<String> values = new ArrayList<>();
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

    private String normalizeNumber(String value) {
        if (value != null && value.matches("\\d+\\.0")) return value.substring(0, value.length() - 2);
        return value;
    }
}
