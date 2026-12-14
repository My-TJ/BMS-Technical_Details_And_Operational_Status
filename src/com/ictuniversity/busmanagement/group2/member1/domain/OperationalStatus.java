package com.ictuniversity.busmanagement.group2.domain;

/** Current bus status and unavailability reason. */
public class OperationalStatus {
    private BusStatus status;
    private String reason;
    private VerificationInfo verification;

    /**
     * Creates an {@link OperationalStatus} with the given status and an empty unavailability reason.
     *
     * @param status initial bus status
     */
    public OperationalStatus(BusStatus status) {
        this.status = status;
        this.reason = "";
    }

    /** @return the current {@link BusStatus} */
    public BusStatus getStatus() { return status; }
    /** @return the reason for unavailability, or empty string if in service */
    public String getReason() { return reason; }
    /** @return the verification metadata, if any */
    public VerificationInfo getVerification() { return verification; }

    /**
     * Updates the operational status, clearing the unavailability reason if set to {@link BusStatus#IN_SERVICE}.
     *
     * @param status new operational status (required)
     * @throws IllegalArgumentException if {@code status} is {@code null}
     */
    public void setStatus(BusStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Operational status is required.");
        }
        this.status = status;
        if (status == BusStatus.IN_SERVICE) {
            this.reason = "";
        }
    }

    /**
     * Sets the reason for unavailability.
     *
     * @param reason non-blank reason when the bus is not in service
     * @throws IllegalArgumentException if the bus is not in service and {@code reason} is null or blank
     */
    public void setReason(String reason) {
        if (status != BusStatus.IN_SERVICE && (reason == null || reason.trim().isEmpty())) {
            throw new IllegalArgumentException("A reason is required when the bus is unavailable.");
        }
        this.reason = reason == null ? "" : reason.trim();
    }

    /** @param verification the verification metadata to associate with this status */
    public void setVerification(VerificationInfo verification) {
        this.verification = verification;
    }
}
