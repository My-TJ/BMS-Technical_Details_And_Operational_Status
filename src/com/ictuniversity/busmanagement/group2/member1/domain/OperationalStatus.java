package com.ictuniversity.busmanagement.group2.domain;

/** Current bus status and unavailability reason. */
public class OperationalStatus {
    private BusStatus status;
    private String reason;
    private VerificationInfo verification;

    public OperationalStatus(BusStatus status) {
        this.status = status;
        this.reason = "";
    }

    public BusStatus getStatus() { return status; }
    public String getReason() { return reason; }
    public VerificationInfo getVerification() { return verification; }

    public void setStatus(BusStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Operational status is required.");
        }
        this.status = status;
        if (status == BusStatus.IN_SERVICE) {
            this.reason = "";
        }
    }

    public void setReason(String reason) {
        if (status != BusStatus.IN_SERVICE && (reason == null || reason.trim().isEmpty())) {
            throw new IllegalArgumentException("A reason is required when the bus is unavailable.");
        }
        this.reason = reason == null ? "" : reason.trim();
    }

    public void setVerification(VerificationInfo verification) {
        this.verification = verification;
    }
}
