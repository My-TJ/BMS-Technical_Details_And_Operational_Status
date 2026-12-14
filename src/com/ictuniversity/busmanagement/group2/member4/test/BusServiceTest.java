package com.ictuniversity.busmanagement.group2;

import com.ictuniversity.busmanagement.group2.domain.Bus;
import com.ictuniversity.busmanagement.group2.repository.JsonDataStore;
import com.ictuniversity.busmanagement.group2.service.BusService;
import com.ictuniversity.busmanagement.group2.service.OperationResult;
import java.nio.file.Files;
import java.nio.file.Path;

/** Standalone tests for BusService behavior. */
public class BusServiceTest {
    /**
     * Entry point for running {@link BusService} tests standalone.
     *
     * @param args command-line arguments (unused)
     * @throws Exception if any test fails
     */
    public static void main(String[] args) throws Exception {
        testCase();
        System.out.println("BusServiceTest passed");
    }

    /**
     * Executes {@link BusService} test assertions.
     *
     * @throws Exception if any assertion fails
     */
    public static void testCase() throws Exception {
        Path temp = Files.createTempFile("bus-service-test", ".json");
        Files.write(temp, "{\"buses\":[]}".getBytes("UTF-8"));
        JsonDataStore store = new JsonDataStore(temp);
        store.loadBuses();
        BusService service = new BusService(store, store);

        Bus bus = new Bus("BUS-TEST-01");
        bus.setMake("Toyota");
        bus.setModel("Coaster");
        bus.setOperationalStatus("In Service");
        OperationResult add = service.addBus(bus);
        if (!add.isSuccessful()) throw new AssertionError(add.getMessage());

        OperationResult duplicate = service.addBus(new Bus("bus-test-01"));
        if (duplicate.isSuccessful()) throw new AssertionError("Duplicate bus ID was accepted");

        if (service.findBus("bus-test-01") == null) throw new AssertionError("Case-insensitive search failed");
        if (!service.searchBuses("coaster").contains(bus)) throw new AssertionError("Combined search failed");
        if (!service.searchBuses("toyota coaster").contains(bus)) throw new AssertionError("Multi-keyword search failed");
        if (!service.searchBuses("nonexistent").isEmpty()) throw new AssertionError("Unexpected search hit");

        OperationResult status = service.updateOperationalStatus(
                "BUS-TEST-01", "Out of Service", "Engine inspection", null, null);
        if (!status.isSuccessful()) throw new AssertionError(status.getMessage());
        if (!service.searchBuses("engine inspection").contains(bus)) {
            throw new AssertionError("Reason search failed");
        }

        Files.deleteIfExists(temp);
    }
}
