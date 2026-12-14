package com.ictuniversity.busmanagement.group2;

import com.ictuniversity.busmanagement.group2.domain.Bus;
import com.ictuniversity.busmanagement.group2.repository.JsonDataStore;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Standalone tests for JSON load/save and migration behavior. */
public class JsonDataStoreTest {
    public static void main(String[] args) throws Exception {
        testCase();
        System.out.println("JsonDataStoreTest passed");
    }

    public static void testCase() throws Exception {
        Path temp = Files.createTempFile("json-data-store-test", ".json");
        Files.write(temp, ("{\"buses\":[{\"busId\":\"BUS-JSON-01\",\"make\":\"Yutong\","
                + "\"operationalStatus\":null,\"reasonForUnavailability\":null,")
                .concat("\"maintenanceRecords\":[]}]}").getBytes("UTF-8"));

        JsonDataStore store = new JsonDataStore(temp);
        List<Bus> loaded = store.loadBuses();
        if (loaded.size() != 1) throw new AssertionError("JSON bus count mismatch");
        if (!"In Service".equals(loaded.get(0).getOperationalStatus())) {
            throw new AssertionError("Status migration failed");
        }

        store.saveBuses(loaded);
        JsonDataStore reloaded = new JsonDataStore(temp);
        if (reloaded.loadBuses().size() != 1) throw new AssertionError("JSON round trip failed");

        Files.deleteIfExists(temp);
    }
}
