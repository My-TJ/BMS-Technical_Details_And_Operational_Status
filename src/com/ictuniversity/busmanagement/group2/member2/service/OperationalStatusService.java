package com.ictuniversity.busmanagement.group2.service;

import com.ictuniversity.busmanagement.group2.domain.BusStatus;

/** Applies operational status validation rules. */
public class OperationalStatusService {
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

    public String normalizeStatus(String status) {
        BusStatus parsed = BusStatus.fromDisplayName(status);
        return parsed == null ? null : parsed.getDisplayName();
    }
}
