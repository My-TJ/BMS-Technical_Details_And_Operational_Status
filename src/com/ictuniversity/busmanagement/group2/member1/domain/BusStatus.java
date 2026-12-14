package com.ictuniversity.busmanagement.group2.domain;

/** Approved operational status codes and display names. */
public enum BusStatus {
    /** Bus is active and available for scheduled service. */
    IN_SERVICE("In Service"),
    /** Bus is not available for service. */
    OUT_OF_SERVICE("Out of Service"),
    /** Bus is currently undergoing maintenance or repair. */
    UNDER_MAINTENANCE("Under Maintenance/Repair");

    private final String displayName;

    BusStatus(String displayName) {
        this.displayName = displayName;
    }

    /**
     * Returns the human-readable display name for this status.
     *
     * @return the display name
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Resolves a {@link BusStatus} from its display name, ignoring case and surrounding whitespace.
     *
     * @param value the display name to match
     * @return the matching {@link BusStatus}, or {@code null} if none matches
     */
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
