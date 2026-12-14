package com.ictuniversity.busmanagement.group2.domain;

/** Approved maintenance categories. */
public enum MaintenanceType {
    /** Scheduled preventive maintenance. */
    PREVENTIVE("Preventive"),
    /** Corrective maintenance to fix a fault. */
    CORRECTIVE("Corrective"),
    /** Routine or safety inspection. */
    INSPECTION("Inspection"),
    /** Repair of damaged or failed components. */
    REPAIR("Repair");

    private final String displayName;

    MaintenanceType(String displayName) {
        this.displayName = displayName;
    }

    /** @return the human-readable display name for this maintenance type */
    public String getDisplayName() {
        return displayName;
    }
}
