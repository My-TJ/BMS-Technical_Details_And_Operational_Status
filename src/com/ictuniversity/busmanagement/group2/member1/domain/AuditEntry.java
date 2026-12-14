package com.ictuniversity.busmanagement.group2.domain;

import java.time.LocalDateTime;

/** Records a field change, previous value, actor, and change time. */
public class AuditEntry {
    private final String fieldName;
    private final String previousValue;
    private final String newValue;
    private final String actor;
    private final LocalDateTime changedAt;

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

    public String getFieldName() { return fieldName; }
    public String getPreviousValue() { return previousValue; }
    public String getNewValue() { return newValue; }
    public String getActor() { return actor; }
    public LocalDateTime getChangedAt() { return changedAt; }
}
