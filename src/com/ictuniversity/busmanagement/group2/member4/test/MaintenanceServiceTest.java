package com.ictuniversity.busmanagement.group2;

import com.ictuniversity.busmanagement.group2.domain.MaintenanceRecord;
import com.ictuniversity.busmanagement.group2.service.MaintenanceService;

/** Standalone tests for maintenance validation and sorting. */
public class MaintenanceServiceTest {
    /**
     * Entry point for running {@link MaintenanceService} tests standalone.
     *
     * @param args command-line arguments (unused)
     */
    public static void main(String[] args) {
        testCase();
        System.out.println("MaintenanceServiceTest passed");
    }

    /** Executes {@link MaintenanceService} test assertions. */
    public static void testCase() {
        MaintenanceService service = new MaintenanceService();

        MaintenanceRecord valid = new MaintenanceRecord(
                "BUS-TEST-01", "14/12/2026", "Preventive",
                "Engine inspection", "Oil filter", "1 day", "Workshop log");
        if (!service.validateForOperation(valid).isSuccessful()) {
            throw new AssertionError("Valid maintenance record was rejected");
        }

        MaintenanceRecord invalid = new MaintenanceRecord(
                "", "31/02/2026", "", "", "", "", "");
        if (service.validateForOperation(invalid).isSuccessful()) {
            throw new AssertionError("Invalid maintenance record was accepted");
        }

        service.add(valid);
        if (service.getHistory("bus-test-01").size() != 1) {
            throw new AssertionError("Maintenance history lookup failed");
        }
    }
}
