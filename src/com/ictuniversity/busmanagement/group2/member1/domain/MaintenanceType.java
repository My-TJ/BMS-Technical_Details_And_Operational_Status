package com.ictuniversity.busmanagement.group2.domain;

/** Approved maintenance categories. */
public enum MaintenanceType {
    PREVENTIVE("Preventive"),
    CORRECTIVE("Corrective"),
    INSPECTION("Inspection"),
    REPAIR("Repair");

    private final String displayName;

    MaintenanceType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
