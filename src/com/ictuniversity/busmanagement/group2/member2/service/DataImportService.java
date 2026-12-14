package com.ictuniversity.busmanagement.group2.service;

import com.ictuniversity.busmanagement.group2.domain.Bus;
import com.ictuniversity.busmanagement.group2.domain.BusStatus;
import com.ictuniversity.busmanagement.group2.domain.MaintenanceRecord;
import com.ictuniversity.busmanagement.group2.repository.JsonDataStore;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

/** Parses external JSON, CSV, and Excel XML files into validated bus and maintenance data. */
public class DataImportService {
    /** Strategy for handling existing records during an import. */
    public enum ImportMode {
        /** Add new records and update existing buses. */
        MERGE,
        /** Add new records and skip buses that already exist. */
        SKIP_EXISTING,
        /** Replace all existing data with the imported dataset. */
        REPLACE
    }

    /** Holds parsed data and non-fatal warnings before applying an import. */
    public static class ImportPreview {
        private final Path sourcePath;
        private final String format;
        private final List<Bus> buses;
        private final List<MaintenanceRecord> maintenanceRecords;
        private final List<String> warnings;

        /**
         * Creates an import preview.
         *
         * @param sourcePath path to the imported file
         * @param format detected file format (e.g. {@code "CSV"} or {@code "JSON"})
         * @param buses parsed bus records
         * @param maintenanceRecords parsed maintenance records
         * @param warnings non-fatal parse warnings
         */
        public ImportPreview(Path sourcePath, String format, List<Bus> buses,
                             List<MaintenanceRecord> maintenanceRecords, List<String> warnings) {
            this.sourcePath = sourcePath;
            this.format = format;
            this.buses = Collections.unmodifiableList(new ArrayList<>(buses));
            this.maintenanceRecords = Collections.unmodifiableList(new ArrayList<>(maintenanceRecords));
            this.warnings = Collections.unmodifiableList(new ArrayList<>(warnings));
        }

        /** @return path to the source file */
        public Path getSourcePath() { return sourcePath; }
        /** @return detected file format */
        public String getFormat() { return format; }
        /** @return unmodifiable list of parsed buses */
        public List<Bus> getBuses() { return buses; }
        /** @return unmodifiable list of parsed maintenance records */
        public List<MaintenanceRecord> getMaintenanceRecords() { return maintenanceRecords; }
        /** @return unmodifiable list of non-fatal warnings */
        public List<String> getWarnings() { return warnings; }
        /** @return {@code true} if no buses or maintenance records were parsed */
        public boolean isEmpty() { return buses.isEmpty() && maintenanceRecords.isEmpty(); }
    }

    /** Summarizes the applied import counts. */
    public static class ImportSummary {
        private final int busesAdded;
        private final int busesUpdated;
        private final int busesSkipped;
        private final int stubBusesCreated;
        private final int maintenanceAdded;
        private final int maintenanceSkipped;

        /**
         * Creates an import summary.
         *
         * @param busesAdded number of new buses added
         * @param busesUpdated number of existing buses updated
         * @param busesSkipped number of buses skipped
         * @param stubBusesCreated number of placeholder buses created for maintenance records
         * @param maintenanceAdded number of maintenance records added
         * @param maintenanceSkipped number of maintenance records skipped
         */
        public ImportSummary(int busesAdded, int busesUpdated, int busesSkipped,
                             int stubBusesCreated, int maintenanceAdded, int maintenanceSkipped) {
            this.busesAdded = busesAdded;
            this.busesUpdated = busesUpdated;
            this.busesSkipped = busesSkipped;
            this.stubBusesCreated = stubBusesCreated;
            this.maintenanceAdded = maintenanceAdded;
            this.maintenanceSkipped = maintenanceSkipped;
        }

        /** @return number of new buses added */
        public int getBusesAdded() { return busesAdded; }
        /** @return number of existing buses updated */
        public int getBusesUpdated() { return busesUpdated; }
        /** @return number of buses skipped */
        public int getBusesSkipped() { return busesSkipped; }
        /** @return number of stub buses created */
        public int getStubBusesCreated() { return stubBusesCreated; }
        /** @return number of maintenance records added */
        public int getMaintenanceAdded() { return maintenanceAdded; }
        /** @return number of maintenance records skipped */
        public int getMaintenanceSkipped() { return maintenanceSkipped; }

        /** @return human-readable summary of the import counts */
        public String formatSummary() {
            return "Import complete: "
                    + busesAdded + " bus(es) added, "
                    + busesUpdated + " updated, "
                    + busesSkipped + " skipped"
                    + (stubBusesCreated > 0 ? " (" + stubBusesCreated + " stub bus(es) created)" : "")
                    + "; "
                    + maintenanceAdded + " maintenance record(s) added, "
                    + maintenanceSkipped + " duplicate(s) skipped.";
        }
    }

    /**
     * Parses a CSV or JSON file into an {@link ImportPreview} without modifying stored data.
     *
     * @param filePath path to the file to parse
     * @return {@link ImportPreview} containing parsed records and any warnings
     * @throws Exception if the file cannot be read or parsed
     */
    public ImportPreview parseFile(Path filePath) throws Exception {
        if (filePath == null) {
            throw new IllegalArgumentException("Import file path is required.");
        }
        Path normalized = filePath.toAbsolutePath().normalize();
        if (!Files.exists(normalized) || !Files.isRegularFile(normalized)) {
            throw new IllegalArgumentException("File not found: " + normalized);
        }

        String raw = new String(Files.readAllBytes(normalized), StandardCharsets.UTF_8);
        String content = stripBom(raw);
        if (content.trim().isEmpty()) {
            throw new IllegalArgumentException("The selected file is empty.");
        }

        String lowerName = normalized.getFileName().toString().toLowerCase(Locale.ROOT);
        String trimmed = content.trim();

        if (lowerName.endsWith(".json") || trimmed.startsWith("{") || trimmed.startsWith("[")) {
            return parseJson(normalized, content);
        }
        if (lowerName.endsWith(".xml") || lowerName.endsWith(".xls") || trimmed.startsWith("<")) {
            return parseExcelXml(normalized, content);
        }
        return parseCsv(normalized, content);
    }

    private ImportPreview parseJson(Path file, String content) {
        List<Bus> buses = new ArrayList<>();
        List<MaintenanceRecord> records = new ArrayList<>();
        List<String> warnings = new ArrayList<>();

        JsonDataStore parserStore = new JsonDataStore(file);
        parserStore.parseJsonInto(content, buses, records);

        List<Bus> validBuses = new ArrayList<>();
        for (int i = 0; i < buses.size(); i++) {
            Bus bus = buses.get(i);
            if (bus.getBusId() == null || bus.getBusId().trim().isEmpty()) {
                warnings.add("JSON bus entry #" + (i + 1) + " skipped: missing Bus ID.");
                continue;
            }
            normalizeBusStatus(bus, warnings, "JSON bus " + bus.getBusId());
            validBuses.add(bus);
        }

        List<MaintenanceRecord> validRecords = new ArrayList<>();
        for (int i = 0; i < records.size(); i++) {
            MaintenanceRecord record = records.get(i);
            try {
                record.validate();
                validRecords.add(record);
            } catch (IllegalArgumentException exception) {
                warnings.add("JSON maintenance entry #" + (i + 1) + " skipped: " + exception.getMessage());
            }
        }

        return new ImportPreview(file, "JSON", validBuses, validRecords, warnings);
    }

    private ImportPreview parseCsv(Path file, String content) {
        List<List<String>> rows = readCsvRows(content);
        return parseTabularRows(file, "CSV", rows);
    }

    private ImportPreview parseExcelXml(Path file, String content) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        try {
            factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
            factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
        } catch (IllegalArgumentException ignored) {
            // Some XML parser implementations do not support these attributes.
        }
        factory.setNamespaceAware(true);

        DocumentBuilder builder = factory.newDocumentBuilder();
        Document doc = builder.parse(new InputSource(new StringReader(content)));

        List<Bus> allBuses = new ArrayList<>();
        List<MaintenanceRecord> allRecords = new ArrayList<>();
        List<String> warnings = new ArrayList<>();

        NodeList worksheets = doc.getElementsByTagName("Worksheet");
        if (worksheets.getLength() == 0) {
            List<List<String>> rows = extractXmlRows(doc.getDocumentElement());
            ImportPreview preview = parseTabularRows(file, "Excel XML", rows);
            return preview;
        }

        for (int w = 0; w < worksheets.getLength(); w++) {
            Element worksheet = (Element) worksheets.item(w);
            List<List<String>> rows = extractXmlRows(worksheet);
            if (!rows.isEmpty()) {
                ImportPreview sheetPreview = parseTabularRows(file, "Excel XML", rows);
                allBuses.addAll(sheetPreview.getBuses());
                allRecords.addAll(sheetPreview.getMaintenanceRecords());
                warnings.addAll(sheetPreview.getWarnings());
            }
        }
        return new ImportPreview(file, "Excel XML", allBuses, allRecords, warnings);
    }

    private List<List<String>> extractXmlRows(Element root) {
        List<List<String>> rows = new ArrayList<>();
        NodeList rowNodes = root.getElementsByTagName("Row");
        for (int r = 0; r < rowNodes.getLength(); r++) {
            Element rowEl = (Element) rowNodes.item(r);
            List<String> rowValues = new ArrayList<>();
            NodeList children = rowEl.getChildNodes();
            for (int c = 0; c < children.getLength(); c++) {
                Node child = children.item(c);
                if (child.getNodeType() != Node.ELEMENT_NODE || !"Cell".equals(localName(child))) {
                    continue;
                }
                Element cellEl = (Element) child;
                String indexAttr = cellEl.getAttributeNS("urn:schemas-microsoft-com:office:spreadsheet", "Index");
                if (indexAttr == null || indexAttr.isEmpty()) {
                    indexAttr = cellEl.getAttribute("ss:Index");
                }
                if (indexAttr != null && !indexAttr.isEmpty()) {
                    try {
                        int targetIndex = Integer.parseInt(indexAttr) - 1;
                        while (rowValues.size() < targetIndex) {
                            rowValues.add("");
                        }
                    } catch (NumberFormatException ignored) {
                        // Ignore malformed index attribute.
                    }
                }
                rowValues.add(extractCellText(cellEl));
            }
            if (!isRowBlank(rowValues)) {
                rows.add(rowValues);
            }
        }
        return rows;
    }

    private String extractCellText(Element cellEl) {
        NodeList dataNodes = cellEl.getElementsByTagName("Data");
        if (dataNodes.getLength() > 0) {
            return dataNodes.item(0).getTextContent().trim();
        }
        return cellEl.getTextContent().trim();
    }

    private String localName(Node node) {
        return node.getLocalName() != null ? node.getLocalName() : node.getNodeName();
    }

    private ImportPreview parseTabularRows(Path file, String format, List<List<String>> rows) {
        List<Bus> buses = new ArrayList<>();
        List<MaintenanceRecord> records = new ArrayList<>();
        List<String> warnings = new ArrayList<>();

        if (rows.isEmpty()) {
            warnings.add("No rows found in " + format + " file.");
            return new ImportPreview(file, format, buses, records, warnings);
        }

        List<String> rawHeaders = rows.get(0);
        Map<String, Integer> headerIndex = new LinkedHashMap<>();
        for (int i = 0; i < rawHeaders.size(); i++) {
            String key = normalizeHeader(rawHeaders.get(i));
            if (!key.isEmpty() && !headerIndex.containsKey(key)) {
                headerIndex.put(key, i);
            }
        }

        boolean isMaintenance = headerIndex.containsKey("maintenancedate")
                || headerIndex.containsKey("repairdescription")
                || headerIndex.containsKey("maintenancetype");

        for (int r = 1; r < rows.size(); r++) {
            List<String> row = rows.get(r);
            if (isRowBlank(row)) {
                continue;
            }
            int rowNumber = r + 1;
            if (isMaintenance) {
                MaintenanceRecord record = mapMaintenanceRow(row, headerIndex);
                try {
                    record.validate();
                    records.add(record);
                } catch (IllegalArgumentException exception) {
                    warnings.add("Row " + rowNumber + " skipped: " + exception.getMessage());
                }
            } else {
                Bus bus = mapBusRow(row, headerIndex);
                if (bus == null || bus.getBusId().isEmpty()) {
                    warnings.add("Row " + rowNumber + " skipped: missing Bus ID.");
                    continue;
                }
                normalizeBusStatus(bus, warnings, "Row " + rowNumber + " (" + bus.getBusId() + ")");
                buses.add(bus);
            }
        }
        return new ImportPreview(file, format, buses, records, warnings);
    }

    private Bus mapBusRow(List<String> row, Map<String, Integer> headers) {
        String busId = cell(row, headers, "busid", "id", "busidentification");
        if (busId == null) {
            return null;
        }
        Bus bus = new Bus(busId);
        bus.setMake(cell(row, headers, "make", "manufacturer", "brand"));
        bus.setModel(cell(row, headers, "model"));
        bus.setYear(cell(row, headers, "year"));
        bus.setFuelType(cell(row, headers, "fueltype", "fuel"));
        bus.setEngineDetails(cell(row, headers, "enginedetails", "engine"));
        bus.setEnginePower(cell(row, headers, "enginepower", "power"));
        bus.setEngineTorque(cell(row, headers, "enginetorque", "torque"));
        bus.setTransmission(cell(row, headers, "transmission", "gearbox"));
        bus.setFuelTankCapacity(cell(row, headers, "fueltankcapacity", "tankcapacity"));
        bus.setFuelConsumption(cell(row, headers, "fuelconsumption", "consumption"));
        bus.setSeatingCapacity(cell(row, headers, "seatingcapacity", "seats", "capacity"));

        String status = cell(row, headers, "operationalstatus", "status");
        if (status != null) {
            bus.setOperationalStatus(status);
        }
        String reason = cell(row, headers, "reason", "reasonforunavailability");
        if (reason != null) {
            bus.setReasonForUnavailability(reason);
        }
        bus.setInformationSource(cell(row, headers, "informationsource", "source"));
        bus.setVerificationDate(cell(row, headers, "verificationdate", "verifieddate"));
        return bus;
    }

    private MaintenanceRecord mapMaintenanceRow(List<String> row, Map<String, Integer> headers) {
        String busId = nonNull(cell(row, headers, "busid", "id", "busidentification"));
        String date = nonNull(cell(row, headers, "maintenancedate", "date"));
        String type = nonNull(cell(row, headers, "maintenancetype", "type"));
        String description = nonNull(cell(row, headers, "repairdescription", "description"));
        String parts = cell(row, headers, "partsreplaced", "parts");
        String downtime = cell(row, headers, "downtime");
        String source = cell(row, headers, "informationsource", "source");
        return new MaintenanceRecord(
                busId,
                date,
                type,
                description,
                parts == null ? "None specified" : parts,
                downtime == null ? "Not specified" : downtime,
                source == null ? "Imported from file" : source);
    }

    private void normalizeBusStatus(Bus bus, List<String> warnings, String context) {
        String rawStatus = bus.getOperationalStatus();
        if (rawStatus == null || rawStatus.trim().isEmpty()) {
            bus.setOperationalStatus("In Service");
            bus.setReasonForUnavailability("");
            return;
        }
        BusStatus resolved = BusStatus.fromDisplayName(rawStatus);
        if (resolved == null) {
            warnings.add(context + ": unrecognized status '" + rawStatus + "', defaulted to In Service.");
            bus.setOperationalStatus("In Service");
            bus.setReasonForUnavailability("");
            return;
        }
        bus.setOperationalStatus(resolved.getDisplayName());
        if (resolved == BusStatus.IN_SERVICE) {
            bus.setReasonForUnavailability("");
        } else if (bus.getReasonForUnavailability() == null
                || bus.getReasonForUnavailability().trim().isEmpty()) {
            bus.setReasonForUnavailability("Imported without specified reason");
            warnings.add(context + ": unavailable status missing reason; placeholder added.");
        }
    }

    private String cell(List<String> row, Map<String, Integer> headers, String... keys) {
        for (String key : keys) {
            Integer idx = headers.get(key);
            if (idx != null && idx >= 0 && idx < row.size()) {
                String value = row.get(idx);
                if (value != null && !value.trim().isEmpty()) {
                    return value.trim();
                }
            }
        }
        return null;
    }

    private String nonNull(String value) {
        return value == null ? "" : value;
    }

    private String normalizeHeader(String header) {
        if (header == null) {
            return "";
        }
        return header.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");
    }

    private boolean isRowBlank(List<String> row) {
        for (String cell : row) {
            if (cell != null && !cell.trim().isEmpty()) {
                return false;
            }
        }
        return true;
    }

    private String stripBom(String text) {
        if (text != null && !text.isEmpty() && text.charAt(0) == '\uFEFF') {
            return text.substring(1);
        }
        return text;
    }

    private List<List<String>> readCsvRows(String content) {
        List<List<String>> rows = new ArrayList<>();
        List<String> currentRow = new ArrayList<>();
        StringBuilder currentCell = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < content.length(); i++) {
            char c = content.charAt(i);
            if (inQuotes) {
                if (c == '"') {
                    if (i + 1 < content.length() && content.charAt(i + 1) == '"') {
                        currentCell.append('"');
                        i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    currentCell.append(c);
                }
            } else {
                if (c == '"') {
                    inQuotes = true;
                } else if (c == ',') {
                    currentRow.add(currentCell.toString());
                    currentCell.setLength(0);
                } else if (c == '\r' || c == '\n') {
                    if (c == '\r' && i + 1 < content.length() && content.charAt(i + 1) == '\n') {
                        i++;
                    }
                    currentRow.add(currentCell.toString());
                    currentCell.setLength(0);
                    if (!isRowBlank(currentRow)) {
                        rows.add(currentRow);
                    }
                    currentRow = new ArrayList<>();
                } else {
                    currentCell.append(c);
                }
            }
        }

        if (currentCell.length() > 0 || !currentRow.isEmpty()) {
            currentRow.add(currentCell.toString());
            if (!isRowBlank(currentRow)) {
                rows.add(currentRow);
            }
        }
        return rows;
    }
}
