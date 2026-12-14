package com.ictuniversity.busmanagement.group2.domain;

import java.time.LocalDateTime;

/** Records a field change, previous value, actor, and change time. */
public class AuditEntry {
    private final String fieldName;
    private final String previousValue;
    private final String newValue;
    private final String actor;
    private final LocalDateTime changedAt;

    /**
     * Creates a new audit entry recording a field modification.
     *
     * @param fieldName name of the modified field (required)
     * @param previousValue value before the change
     * @param newValue value after the change
     * @param actor identifier of the user or system performing the change
     * @throws IllegalArgumentException if {@code fieldName} is null or blank
     */
    public AuditEntry(String fieldName, String previousValue, String newValue, String actor) {
        if (fieldName == null || fieldName.trim().isEmpty()) {
            throw new IllegalArgumentException("Audit field name is required.");
        }
        this.fieldName = fieldName.trim();
        this.previousValue = previousValue;
        this.newValue = newValue;
        this.actor = actor == null ? "SYSTEM" : actor.trim();
        this.changedAt = LocalDateTime.now();
    }

    /** @return the name of the modified field */
    public String getFieldName() { return fieldName; }
    /** @return the value before the change */
    public String getPreviousValue() { return previousValue; }
    /** @return the value after the change */
    public String getNewValue() { return newValue; }
    /** @return the actor who performed the change */
    public String getActor() { return actor; }
    /** @return the timestamp when the change occurred */
    public LocalDateTime getChangedAt() { return changedAt; }
}
