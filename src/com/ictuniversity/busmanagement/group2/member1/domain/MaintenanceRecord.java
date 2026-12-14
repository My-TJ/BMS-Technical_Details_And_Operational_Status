package com.ictuniversity.busmanagement.group2.domain;

/** Represents a documented maintenance or repair record. */
public class MaintenanceRecord {
    private String busId;
    private String maintenanceDate;
    private String maintenanceType;
    private String repairDescription;
    private String partsReplaced;
    private String downtime;
    private String informationSource;

    public MaintenanceRecord(String busId, String maintenanceDate, String maintenanceType,
                             String repairDescription, String partsReplaced,
                             String downtime, String informationSource) {
        this.busId = busId == null ? "" : busId.trim();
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

    public void validate() {
        if (busId == null || busId.trim().isEmpty()) {
            throw new IllegalArgumentException("Bus ID is required.");
        }
        if (maintenanceDate == null || maintenanceDate.trim().isEmpty()) {
            throw new IllegalArgumentException("Maintenance date is required.");
        }
        if (maintenanceType == null || maintenanceType.trim().isEmpty()) {
            throw new IllegalArgumentException("Maintenance type is required.");
        }
        if (repairDescription == null || repairDescription.trim().isEmpty()) {
            throw new IllegalArgumentException("Repair description is required.");
        }
    }
}
