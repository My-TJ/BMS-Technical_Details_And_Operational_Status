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

    /**
     * Creates a new maintenance or repair record.
     *
     * @param busId identifier of the bus
     * @param maintenanceDate date of maintenance
     * @param maintenanceType category of maintenance
     * @param repairDescription description of the repair or work performed
     * @param partsReplaced parts replaced during maintenance
     * @param downtime downtime duration or period
     * @param informationSource source of the record information
     */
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

    /** @return the bus identifier */
    public String getBusId() { return busId; }
    /** @return the maintenance date */
    public String getMaintenanceDate() { return maintenanceDate; }
    /** @return the maintenance type */
    public String getMaintenanceType() { return maintenanceType; }
    /** @return the repair description */
    public String getRepairDescription() { return repairDescription; }
    /** @return the parts replaced */
    public String getPartsReplaced() { return partsReplaced; }
    /** @return the downtime duration or period */
    public String getDowntime() { return downtime; }
    /** @return the source of the record information */
    public String getInformationSource() { return informationSource; }

    /**
     * Validates that required fields (bus ID, date, type, and repair description) are present.
     *
     * @throws IllegalArgumentException if any required field is null or blank
     */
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
