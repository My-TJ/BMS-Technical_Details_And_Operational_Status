package com.ictuniversity.busmanagement.group2.repository;

import com.ictuniversity.busmanagement.group2.app.AppConfig;
import com.ictuniversity.busmanagement.group2.domain.Bus;
import com.ictuniversity.busmanagement.group2.domain.MaintenanceRecord;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** JSON implementation of persistence and in-memory repository operations. */
public class JsonDataStore implements DataStore, BusRepository, MaintenanceRepository {
    private final Path dataFile;
    private final BackupService backupService;
    private final DataMigrationService migrationService;
    private final List<Bus> buses;
    private final List<MaintenanceRecord> maintenanceRecords;

    /** Creates a {@link JsonDataStore} using the default application data file path. */
    public JsonDataStore() {
        this(AppConfig.getDataFilePath());
    }

    /**
     * Creates a {@link JsonDataStore} backed by the specified JSON file.
     *
     * @param dataFile path to the JSON data file
     */
    public JsonDataStore(Path dataFile) {
        this.dataFile = dataFile;
        this.backupService = new BackupService();
        this.migrationService = new DataMigrationService();
        this.buses = new ArrayList<>();
        this.maintenanceRecords = new ArrayList<>();
    }

    @Override
    public List<Bus> loadBuses() throws Exception {
        buses.clear();
        maintenanceRecords.clear(); // Clear maintenance records when reloading
        if (!Files.exists(dataFile)) {
            return Collections.unmodifiableList(new ArrayList<>(buses));
        }

        String json = new String(Files.readAllBytes(dataFile), StandardCharsets.UTF_8);
        parseJsonInto(json, buses, maintenanceRecords);
        migrationService.migrate(buses);
        return Collections.unmodifiableList(new ArrayList<>(buses));
    }

    /**
     * Parses a {@code buses.json}-compatible payload into the provided target lists.
     *
     * @param json JSON string payload
     * @param targetBuses list to populate with parsed {@link Bus} instances
     * @param targetRecords list to populate with parsed {@link MaintenanceRecord} instances
     */
    public void parseJsonInto(String json, List<Bus> targetBuses, List<MaintenanceRecord> targetRecords) {
        if (json == null || json.trim().isEmpty()) {
            return;
        }
        Object parsed = new JsonParser(json).parse();
        if (parsed instanceof Map) {
            Map<?, ?> root = (Map<?, ?>) parsed;
            Object busValues = root.get("buses");
            if (busValues instanceof List) {
                for (Object value : (List<?>) busValues) {
                    if (value instanceof Map) {
                        Map<?, ?> busMap = (Map<?, ?>) value;
                        targetBuses.add(busFromMap(busMap));
                        extractMaintenanceFromMap(busMap, targetRecords);
                    }
                }
            } else if (root.containsKey("busId")) {
                targetBuses.add(busFromMap(root));
                extractMaintenanceFromMap(root, targetRecords);
            }
            Object topLevelMaintenance = root.get("maintenanceRecords");
            if (topLevelMaintenance instanceof List) {
                for (Object value : (List<?>) topLevelMaintenance) {
                    if (value instanceof Map) {
                        MaintenanceRecord record = maintenanceFromMap((Map<?, ?>) value, "");
                        if (!record.getBusId().isEmpty()) {
                            targetRecords.add(record);
                        }
                    }
                }
            }
        } else if (parsed instanceof List) {
            for (Object value : (List<?>) parsed) {
                if (value instanceof Map) {
                    Map<?, ?> busMap = (Map<?, ?>) value;
                    if (busMap.containsKey("busId")) {
                        targetBuses.add(busFromMap(busMap));
                        extractMaintenanceFromMap(busMap, targetRecords);
                    }
                }
            }
        }
        migrationService.migrate(targetBuses);
    }

    @Override
    public void saveBuses(List<Bus> busesToSave) throws Exception {
        buses.clear();
        if (busesToSave != null) {
            buses.addAll(busesToSave);
        }
        writeJson(buildJson(buses, maintenanceRecords));
    }

    @Override
    public List<MaintenanceRecord> loadMaintenanceRecords() throws Exception {
        if (buses.isEmpty()) {
            loadBuses();
        }
        return Collections.unmodifiableList(new ArrayList<>(maintenanceRecords));
    }

    @Override
    public void saveMaintenanceRecords(List<MaintenanceRecord> records) throws Exception {
        maintenanceRecords.clear();
        if (records != null) {
            maintenanceRecords.addAll(records);
        }
        writeJson(buildJson(buses, maintenanceRecords));
    }

    @Override
    public List<Bus> findAll() {
        List<Bus> sorted = new ArrayList<>(buses);
        Collections.sort(sorted, (a, b) -> a.getBusId().compareToIgnoreCase(b.getBusId()));
        return Collections.unmodifiableList(sorted);
    }

    @Override
    public Bus findById(String busId) {
        if (busId == null) return null;
        for (Bus bus : buses) {
            if (bus.getBusId().equalsIgnoreCase(busId.trim())) return bus;
        }
        return null;
    }

    @Override
    public boolean save(Bus bus) {
        if (bus == null || bus.getBusId() == null || bus.getBusId().trim().isEmpty()) {
            return false;
        }
        String normalizedId = bus.getBusId().trim();
        for (int i = 0; i < buses.size(); i++) {
            if (buses.get(i).getBusId().equalsIgnoreCase(normalizedId)) {
                buses.set(i, bus);
                return true;
            }
        }
        buses.add(bus);
        return true;
    }

    @Override
    public boolean deleteById(String busId) {
        Bus bus = findById(busId);
        if (bus == null) return false;
        buses.remove(bus);
        maintenanceRecords.removeIf(record ->
                record.getBusId().equalsIgnoreCase(busId.trim()));
        return true;
    }

    @Override
    public List<MaintenanceRecord> findAllMaintenanceRecords() {
        return Collections.unmodifiableList(new ArrayList<>(maintenanceRecords));
    }

    @Override
    public List<MaintenanceRecord> findMaintenanceByBusId(String busId) {
        List<MaintenanceRecord> result = new ArrayList<>();
        if (busId == null) return result;
        for (MaintenanceRecord record : maintenanceRecords) {
            if (record.getBusId().equalsIgnoreCase(busId.trim())) result.add(record);
        }
        return Collections.unmodifiableList(result);
    }

    @Override
    public boolean saveMaintenanceRecord(MaintenanceRecord record) {
        if (record == null || record.getBusId() == null
                || record.getBusId().trim().isEmpty() || findById(record.getBusId()) == null) {
            return false;
        }
        maintenanceRecords.add(record);
        return true;
    }

    @Override
    public boolean deleteMaintenanceByBusId(String busId) {
        if (busId == null) return false;
        return maintenanceRecords.removeIf(record ->
                record.getBusId().equalsIgnoreCase(busId.trim()));
    }

    private void extractMaintenanceFromMap(Map<?, ?> busMap, List<MaintenanceRecord> targetRecords) {
        Object records = busMap.get("maintenanceRecords");
        if (!(records instanceof List)) return;
        String fallbackBusId = string(busMap.get("busId"), "");
        for (Object value : (List<?>) records) {
            if (!(value instanceof Map)) continue;
            targetRecords.add(maintenanceFromMap((Map<?, ?>) value, fallbackBusId));
        }
    }

    private MaintenanceRecord maintenanceFromMap(Map<?, ?> map, String fallbackBusId) {
        return new MaintenanceRecord(
                string(map.get("busId"), fallbackBusId),
                string(map.get("maintenanceDate"), ""),
                string(map.get("maintenanceType"), ""),
                string(map.get("repairDescription"), ""),
                string(map.get("partsReplaced"), ""),
                string(map.get("downtime"), ""),
                string(map.get("informationSource"), ""));
    }

    private Bus busFromMap(Map<?, ?> map) {
        Bus bus = new Bus(string(map.get("busId"), ""));
        bus.setMake(string(map.get("make"), null));
        bus.setModel(string(map.get("model"), null));
        bus.setYear(string(map.get("year"), null));
        bus.setFuelType(string(map.get("fuelType"), null));
        bus.setEngineDetails(string(map.get("engineDetails"), null));
        bus.setEnginePower(string(map.get("enginePower"), null));
        bus.setEngineTorque(string(map.get("engineTorque"), null));
        bus.setTransmission(string(map.get("transmission"), null));
        bus.setFuelTankCapacity(string(map.get("fuelTankCapacity"), null));
        bus.setFuelConsumption(string(map.get("fuelConsumption"), null));
        Object seating = map.get("seatingCapacity");
        bus.setSeatingCapacity(seating == null ? null : String.valueOf(seating));
        bus.setOperationalStatus(string(map.get("operationalStatus"), "In Service"));
        bus.setReasonForUnavailability(string(map.get("reasonForUnavailability"), ""));
        bus.setInformationSource(string(map.get("informationSource"), null));
        bus.setVerificationDate(string(map.get("verificationDate"), null));
        return bus;
    }

    private void writeJson(String json) throws IOException {
        Path parent = dataFile.toAbsolutePath().normalize().getParent();
        if (parent != null) Files.createDirectories(parent);

        if (Files.exists(dataFile)) {
            backupService.createBackup(dataFile);
        }

        Path temp = dataFile.resolveSibling(dataFile.getFileName() + ".tmp");
        Files.write(temp, json.getBytes(StandardCharsets.UTF_8),
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING,
                StandardOpenOption.WRITE);
        try {
            Files.move(temp, dataFile, StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException exception) {
            Files.move(temp, dataFile, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private String buildJson(List<Bus> busList, List<MaintenanceRecord> recordList) {
        StringBuilder json = new StringBuilder();
        json.append("{\n  \"buses\": [\n");
        for (int i = 0; i < busList.size(); i++) {
            Bus bus = busList.get(i);
            json.append("    ").append(objectToJson(bus, recordList)).append(i + 1 < busList.size() ? ",\n" : "\n");
        }
        return json.append("  ]\n}\n").toString();
    }

    private String objectToJson(Bus bus, List<MaintenanceRecord> recordList) {
        StringBuilder json = new StringBuilder("{");
        field(json, "busId", bus.getBusId());
        field(json, "make", bus.getMake());
        field(json, "model", bus.getModel());
        field(json, "year", bus.getYear());
        field(json, "fuelType", bus.getFuelType());
        field(json, "engineDetails", bus.getEngineDetails());
        field(json, "enginePower", bus.getEnginePower());
        field(json, "engineTorque", bus.getEngineTorque());
        field(json, "transmission", bus.getTransmission());
        field(json, "fuelTankCapacity", bus.getFuelTankCapacity());
        field(json, "fuelConsumption", bus.getFuelConsumption());

        String seating = bus.getSeatingCapacity();
        json.append("\n      \"seatingCapacity\": ");
        if (seating != null && seating.matches("\\d+")) {
            json.append(seating);
        } else {
            json.append(seating == null ? "null" : quote(seating));
        }
        json.append(',');

        field(json, "operationalStatus", bus.getOperationalStatus());
        field(json, "reasonForUnavailability", bus.getReasonForUnavailability());
        field(json, "informationSource", bus.getInformationSource());
        field(json, "verificationDate", bus.getVerificationDate());

        json.append("\n      \"maintenanceRecords\": [");
        int count = 0;
        for (MaintenanceRecord record : recordList) {
            if (!record.getBusId().equalsIgnoreCase(bus.getBusId())) continue;
            if (count++ > 0) json.append(',');
            json.append("\n        {");
            field(json, "busId", record.getBusId());
            field(json, "maintenanceDate", record.getMaintenanceDate());
            field(json, "maintenanceType", record.getMaintenanceType());
            field(json, "repairDescription", record.getRepairDescription());
            field(json, "partsReplaced", record.getPartsReplaced());
            field(json, "downtime", record.getDowntime());
            field(json, "informationSource", record.getInformationSource());
            if (json.charAt(json.length() - 1) == ',') {
                json.deleteCharAt(json.length() - 1);
            }
            json.append("\n        }");
        }
        json.append(count == 0 ? " ]" : "\n      ]");
        json.append("\n    }");
        return json.toString();
    }

    private void field(StringBuilder json, String name, String value) {
        json.append("\n      \"").append(name).append("\": ").append(value == null ? "null" : quote(value));
        json.append(',');
    }

    private String string(Object value, String fallback) {
        return value == null ? fallback : String.valueOf(value);
    }

    private static String quote(String value) {
        StringBuilder result = new StringBuilder("\"");
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '"': result.append("\\\""); break;
                case '\\': result.append("\\\\"); break;
                case '\n': result.append("\\n"); break;
                case '\r': result.append("\\r"); break;
                case '\t': result.append("\\t"); break;
                default:
                    if (c < 0x20) result.append(String.format("\\u%04x", (int) c));
                    else result.append(c);
            }
        }
        return result.append('"').toString();
    }

    /** Small JSON parser for the buses.json structure. */
    private static class JsonParser {
        private final String text;
        private int position;

        JsonParser(String text) { this.text = text; }

        Object parse() {
            skipWhitespace();
            Object value = parseValue();
            skipWhitespace();
            if (position != text.length()) throw new IllegalArgumentException("Unexpected JSON content at position " + position);
            return value;
        }

        private Object parseValue() {
            skipWhitespace();
            if (position >= text.length()) throw new IllegalArgumentException("Unexpected end of JSON");
            char c = text.charAt(position);
            if (c == '{') return parseObject();
            if (c == '[') return parseArray();
            if (c == '"') return parseString();
            if (text.startsWith("true", position)) { position += 4; return Boolean.TRUE; }
            if (text.startsWith("false", position)) { position += 5; return Boolean.FALSE; }
            if (text.startsWith("null", position)) { position += 4; return null; }
            if (c == '-' || Character.isDigit(c)) return parseNumber();
            throw new IllegalArgumentException("Invalid JSON at position " + position);
        }

        private Map<String, Object> parseObject() {
            Map<String, Object> map = new LinkedHashMap<>();
            position++;
            skipWhitespace();
            if (consume('}')) return map;
            while (true) {
                skipWhitespace();
                if (position >= text.length() || text.charAt(position) != '"')
                    throw new IllegalArgumentException("Expected object key at position " + position);
                String key = parseString();
                skipWhitespace();
                expect(':');
                Object value = parseValue();
                map.put(key, value);
                skipWhitespace();
                if (consume('}')) return map;
                expect(',');
            }
        }

        private List<Object> parseArray() {
            List<Object> list = new ArrayList<>();
            position++;
            skipWhitespace();
            if (consume(']')) return list;
            while (true) {
                list.add(parseValue());
                skipWhitespace();
                if (consume(']')) return list;
                expect(',');
            }
        }

        private String parseString() {
            position++;
            StringBuilder value = new StringBuilder();
            while (position < text.length()) {
                char c = text.charAt(position++);
                if (c == '"') return value.toString();
                if (c == '\\') {
                    if (position >= text.length()) throw new IllegalArgumentException("Invalid JSON escape");
                    char escaped = text.charAt(position++);
                    switch (escaped) {
                        case '"': value.append('"'); break;
                        case '\\': value.append('\\'); break;
                        case '/': value.append('/'); break;
                        case 'b': value.append('\b'); break;
                        case 'f': value.append('\f'); break;
                        case 'n': value.append('\n'); break;
                        case 'r': value.append('\r'); break;
                        case 't': value.append('\t'); break;
                        case 'u':
                            if (position + 4 > text.length()) throw new IllegalArgumentException("Invalid Unicode escape");
                            value.append((char) Integer.parseInt(text.substring(position, position + 4), 16));
                            position += 4;
                            break;
                        default: throw new IllegalArgumentException("Invalid JSON escape: \\" + escaped);
                    }
                } else {
                    value.append(c);
                }
            }
            throw new IllegalArgumentException("Unterminated JSON string");
        }

        private Number parseNumber() {
            int start = position;
            if (text.charAt(position) == '-') position++;
            while (position < text.length() && Character.isDigit(text.charAt(position))) position++;
            if (position < text.length() && text.charAt(position) == '.') {
                position++;
                while (position < text.length() && Character.isDigit(text.charAt(position))) position++;
            }
            if (position < text.length() && (text.charAt(position) == 'e' || text.charAt(position) == 'E')) {
                position++;
                if (position < text.length() && (text.charAt(position) == '+' || text.charAt(position) == '-')) position++;
                while (position < text.length() && Character.isDigit(text.charAt(position))) position++;
            }
            String number = text.substring(start, position);
            try {
                return number.contains(".") || number.toLowerCase().contains("e")
                        ? Double.valueOf(number) : Long.valueOf(number);
            } catch (NumberFormatException exception) {
                throw new IllegalArgumentException("Invalid JSON number", exception);
            }
        }

        private void skipWhitespace() {
            while (position < text.length()) {
                char c = text.charAt(position);
                if (c == ' ' || c == '\n' || c == '\r' || c == '\t') position++;
                else break;
            }
        }

        private boolean consume(char expected) {
            if (position < text.length() && text.charAt(position) == expected) {
                position++;
                return true;
            }
            return false;
        }

        private void expect(char expected) {
            if (!consume(expected)) throw new IllegalArgumentException("Expected '" + expected
                    + "' at position " + position);
        }
    }
}
