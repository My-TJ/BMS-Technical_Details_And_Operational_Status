package com.ictuniversity.busmanagement.group2;

/** Runs the Member 4 standalone test suite. */
public class AllTests {
    public static void main(String[] args) throws Exception {
        BusTest.testCase();
        BusServiceTest.testCase();
        JsonDataStoreTest.testCase();
        MaintenanceServiceTest.testCase();
        DataImportServiceTest.testCase();
        System.out.println("All Member 4 tests passed.");
    }
}
