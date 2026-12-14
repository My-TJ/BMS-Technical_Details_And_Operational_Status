package com.ictuniversity.busmanagement.group2;

import com.ictuniversity.busmanagement.group2.domain.Bus;

/** Standalone tests for bus normalization and status validation. */
public class BusTest {
    /**
     * Entry point for running {@link Bus} domain tests standalone.
     *
     * @param args command-line arguments (unused)
     */
    public static void main(String[] args) {
        testCase();
        System.out.println("BusTest passed");
    }

    /** Executes {@link Bus} domain test assertions. */
    public static void testCase() {
        Bus bus = new Bus("  BUS-TEST-01  ");
        if (!"BUS-TEST-01".equals(bus.getBusId())) throw new AssertionError("Bus ID was not normalized");

        bus.setSeatingCapacity("30");
        if (!"30".equals(bus.getSeatingCapacity())) throw new AssertionError("Seating capacity mismatch");

        bus.setOperationalStatus("Out of Service");
        try {
            bus.validate();
            throw new AssertionError("Unavailable bus accepted without reason");
        } catch (IllegalArgumentException expected) {
            // Expected validation failure.
        }

        bus.setReasonForUnavailability("Engine inspection");
        bus.validate();
    }
}
