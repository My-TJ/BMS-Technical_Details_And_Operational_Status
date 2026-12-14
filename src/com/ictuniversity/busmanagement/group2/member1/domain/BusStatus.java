package com.ictuniversity.busmanagement.group2.domain;

/** Approved operational status codes and display names. */
public enum BusStatus {
    IN_SERVICE("In Service"),
    OUT_OF_SERVICE("Out of Service"),
    UNDER_MAINTENANCE("Under Maintenance/Repair");

    private final String displayName;

    BusStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static BusStatus fromDisplayName(String value) {
        if (value == null) {
            return null;
        }
        for (BusStatus status : values()) {
            if (status.displayName.equalsIgnoreCase(value.trim())) {
                return status;
            }
        }
        return null;
    }
}
