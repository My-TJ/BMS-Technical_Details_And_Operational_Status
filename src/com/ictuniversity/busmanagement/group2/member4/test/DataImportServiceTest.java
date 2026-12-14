package com.ictuniversity.busmanagement.group2;

import com.ictuniversity.busmanagement.group2.domain.Bus;
import com.ictuniversity.busmanagement.group2.domain.MaintenanceRecord;
import com.ictuniversity.busmanagement.group2.repository.JsonDataStore;
import com.ictuniversity.busmanagement.group2.service.BusService;
import com.ictuniversity.busmanagement.group2.service.DataImportService;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** Standalone tests for JSON, CSV, and Excel XML file imports. */
public class DataImportServiceTest {
    /**
     * Entry point for running {@link DataImportService} tests standalone.
     *
     * @param args command-line arguments (unused)
     * @throws Exception if any test fails
     */
    public static void main(String[] args) throws Exception {
        testCase();
        System.out.println("DataImportServiceTest passed");
    }

    /**
     * Executes {@link DataImportService} test assertions.
     *
     * @throws Exception if any assertion fails
     */
    public static void testCase() throws Exception {
        Path storeFile = Files.createTempFile("import-store", ".json");
        Files.write(storeFile, "{\"buses\":[]}".getBytes(StandardCharsets.UTF_8));
        JsonDataStore store = new JsonDataStore(storeFile);
        store.loadBuses();
        BusService service = new BusService(store, store);
        DataImportService importer = new DataImportService();

        Bus existing = new Bus("BUS-01");
        existing.setMake("Toyota");
        service.addBus(existing);

        // 1. Test CSV import (merge updates BUS-01 and adds BUS-02)
        Path csvFile = Files.createTempFile("buses-import", ".csv");
        String csv = "Bus ID,Make,Model,Fuel Type,Operational Status,Reason\n"
                + "BUS-01,,Coaster,Diesel,In Service,\n"
                + "BUS-02,Yutong,ZK6122H9,Diesel,Out of Service,Alternator failure\n";
        Files.write(csvFile, csv.getBytes(StandardCharsets.UTF_8));

        DataImportService.ImportPreview csvPreview = importer.parseFile(csvFile);
        if (!"CSV".equals(csvPreview.getFormat()) || csvPreview.getBuses().size() != 2) {
            throw new AssertionError("CSV preview parse failed");
        }
        DataImportService.ImportSummary mergeSummary =
                service.importData(csvPreview, DataImportService.ImportMode.MERGE);
        if (mergeSummary.getBusesAdded() != 1 || mergeSummary.getBusesUpdated() != 1) {
            throw new AssertionError("CSV merge counts mismatch");
        }
        if (!"Toyota".equals(service.findBus("BUS-01").getMake())
                || !"Coaster".equals(service.findBus("BUS-01").getModel())) {
            throw new AssertionError("CSV merge did not preserve/update fields");
        }

        // 2. Test maintenance CSV import + duplicate avoidance + stub bus creation
        Path maintCsv = Files.createTempFile("maint-import", ".csv");
        String maintContent = "Bus ID,Maintenance Date,Maintenance Type,Repair Description,Parts Replaced,Downtime,Information Source\n"
                + "BUS-01,14/12/2026,Preventive,Oil change,Oil filter,2 hours,Workshop\n"
                + "BUS-03,14/12/2026,Corrective,\"Brake pad, rotor check\",Brake pads,1 day,Workshop\n";
        Files.write(maintCsv, maintContent.getBytes(StandardCharsets.UTF_8));

        DataImportService.ImportPreview maintPreview = importer.parseFile(maintCsv);
        DataImportService.ImportSummary maintSummary =
                service.importData(maintPreview, DataImportService.ImportMode.MERGE);
        if (maintSummary.getMaintenanceAdded() != 2 || maintSummary.getStubBusesCreated() != 1) {
            throw new AssertionError("Maintenance CSV import counts mismatch");
        }
        DataImportService.ImportSummary dupSummary =
                service.importData(maintPreview, DataImportService.ImportMode.MERGE);
        if (dupSummary.getMaintenanceAdded() != 0 || dupSummary.getMaintenanceSkipped() != 2) {
            throw new AssertionError("Duplicate maintenance record was not skipped");
        }

        // 3. Test Excel XML import with REPLACE mode
        Path xmlFile = Files.createTempFile("buses-import", ".xml");
        String xml = "<?xml version=\"1.0\"?>\n"
                + "<Workbook xmlns=\"urn:schemas-microsoft-com:office:spreadsheet\">\n"
                + "<Worksheet Name=\"Buses\"><Table>\n"
                + "<Row><Cell><Data>Bus ID</Data></Cell><Cell><Data>Make</Data></Cell><Cell><Data>Model</Data></Cell></Row>\n"
                + "<Row><Cell><Data>BUS-XML-01</Data></Cell><Cell><Data>Mercedes</Data></Cell><Cell><Data>Sprinter</Data></Cell></Row>\n"
                + "</Table></Worksheet></Workbook>";
        Files.write(xmlFile, xml.getBytes(StandardCharsets.UTF_8));

        DataImportService.ImportPreview xmlPreview = importer.parseFile(xmlFile);
        if (!"Excel XML".equals(xmlPreview.getFormat()) || xmlPreview.getBuses().size() != 1) {
            throw new AssertionError("Excel XML parse failed");
        }
        service.importData(xmlPreview, DataImportService.ImportMode.REPLACE);
        if (service.getBusCount() != 1 || service.findBus("BUS-XML-01") == null) {
            throw new AssertionError("Replace import mode failed");
        }

        // 4. Test JSON import with SKIP_EXISTING
        Path jsonFile = Files.createTempFile("buses-import", ".json");
        String json = "{\"buses\":[{\"busId\":\"BUS-XML-01\",\"make\":\"Ignored\"},"
                + "{\"busId\":\"BUS-JSON-02\",\"make\":\"King Long\",\"operationalStatus\":\"In Service\","
                + "\"maintenanceRecords\":[{\"busId\":\"BUS-JSON-02\",\"maintenanceDate\":\"10/12/2026\","
                + "\"maintenanceType\":\"Inspection\",\"repairDescription\":\"Annual check\"}]}]}";
        Files.write(jsonFile, json.getBytes(StandardCharsets.UTF_8));

        DataImportService.ImportPreview jsonPreview = importer.parseFile(jsonFile);
        DataImportService.ImportSummary jsonSummary =
                service.importData(jsonPreview, DataImportService.ImportMode.SKIP_EXISTING);
        if (jsonSummary.getBusesAdded() != 1 || jsonSummary.getBusesSkipped() != 1
                || jsonSummary.getMaintenanceAdded() != 1) {
            throw new AssertionError("JSON skip-existing import failed");
        }
        if (!"Mercedes".equals(service.findBus("BUS-XML-01").getMake())) {
            throw new AssertionError("SKIP_EXISTING modified an existing bus");
        }

        MaintenanceRecord rec = service.getMaintenanceHistory("BUS-JSON-02").get(0);
        if (!"Annual check".equals(rec.getRepairDescription())) {
            throw new AssertionError("JSON nested maintenance record mismatch");
        }

        Files.deleteIfExists(storeFile);
        Files.deleteIfExists(csvFile);
        Files.deleteIfExists(maintCsv);
        Files.deleteIfExists(xmlFile);
        Files.deleteIfExists(jsonFile);
    }
}
