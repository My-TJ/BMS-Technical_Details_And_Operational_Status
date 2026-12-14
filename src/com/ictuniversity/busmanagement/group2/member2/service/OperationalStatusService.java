package com.ictuniversity.busmanagement.group2.service;

import com.ictuniversity.busmanagement.group2.domain.BusStatus;

/** Applies operational status validation rules. */
public class OperationalStatusService {
    /**
     * Validates an operational status and its accompanying unavailability reason.
     *
     * @param status operational status display name
     * @param reason reason for unavailability (required when not "In Service")
     * @return {@link OperationResult} indicating whether the status/reason pair is valid
     */
    public OperationResult validate(String status, String reason) {
        BusStatus parsed = BusStatus.fromDisplayName(status);
        if (parsed == null) {
            return OperationResult.failure("Invalid operational status.");
        }
        if (parsed != BusStatus.IN_SERVICE && (reason == null || reason.trim().isEmpty())) {
            return OperationResult.failure("A reason is required for unavailable buses.");
        }
        return OperationResult.success(parsed.getDisplayName());
    }

    /**
     * Normalizes a status string to its canonical {@link BusStatus} display name.
     *
     * @param status raw status string
     * @return canonical display name, or {@code null} if unrecognized
     */
    public String normalizeStatus(String status) {
        BusStatus parsed = BusStatus.fromDisplayName(status);
        return parsed == null ? null : parsed.getDisplayName();
    }
}
