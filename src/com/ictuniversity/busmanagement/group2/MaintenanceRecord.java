/*
 * RESTRUCTURING NOTES — EXISTING CLASS
 * Keep temporarily for application compatibility.
 * Add: record ID, timestamps, MaintenanceType, DowntimePeriod, and ValidationInfo.
 * Separate: display/console behavior into ConsoleFormatter and persistence into repositories.
 * Rename: consider stronger names for free-text parts/downtime fields.
 * Owner: Member 1 (domain model), with Member 2 for maintenance operations.
 */
package com.ictuniversity.busmanagement.group2;

/**
 * Represents a documented maintenance or repair record
 * for an ICT University bus.
 *
 * @author Group 2 - ICT University
 * @version 1.0
 */
public class MaintenanceRecord {

    private String busId;
    private String maintenanceDate;
    private String maintenanceType;
    private String repairDescription;
    private String partsReplaced;
    private String downtime;
    private String informationSource;

    /**
     * Constructor: creates a complete maintenance service record.
     */
    public MaintenanceRecord(String busId, String maintenanceDate, String maintenanceType,
                             String repairDescription, String partsReplaced,
                             String downtime, String informationSource) {
        this.busId = busId;
        this.maintenanceDate = maintenanceDate;
        this.maintenanceType = maintenanceType;
        this.repairDescription = repairDescription;
        this.partsReplaced = partsReplaced;
        this.downtime = downtime;
        this.informationSource = informationSource;
    }

    public String getBusId() { return busId; }
    public String getMaintenanceDate() { return maintenanceDate; }
    public String getMaintenanceType() { return maintenanceType; }
    public String getRepairDescription() { return repairDescription; }
    public String getPartsReplaced() { return partsReplaced; }
    public String getDowntime() { return downtime; }
    public String getInformationSource() { return informationSource; }

    /**
     * Prints the details of this maintenance record to the console.
     */
    public void displayDetails() {
        System.out.println("----------------------------------------");
        System.out.println("Bus ID            : " + busId);
        System.out.println("Maintenance Date  : " + maintenanceDate);
        System.out.println("Maintenance Type  : " + maintenanceType);
        System.out.println("Repair Description: " + repairDescription);
        System.out.println("Parts Replaced    : " + partsReplaced);
        System.out.println("Downtime          : " + downtime);
        System.out.println("Information Source: " + informationSource);
        System.out.println("----------------------------------------");
    }
}
