package com.ictuniversity.busmanagement.group2.domain;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/** Validated start and end dates for a downtime period. */
public class DowntimePeriod {
    private final LocalDate startDate;
    private final LocalDate endDate;

    /**
     * Creates a validated downtime period from start and end date strings in {@code DD/MM/YYYY} format.
     *
     * @param startDate start date string ({@code DD/MM/YYYY})
     * @param endDate end date string ({@code DD/MM/YYYY})
     * @throws IllegalArgumentException if either date is missing, invalid, or {@code endDate} precedes {@code startDate}
     */
    public DowntimePeriod(String startDate, String endDate) {
        this.startDate = parse(startDate, "start");
        this.endDate = parse(endDate, "end");
        if (this.endDate.isBefore(this.startDate)) {
            throw new IllegalArgumentException("Downtime end date cannot be before its start date.");
        }
    }

    /** @return the downtime start date */
    public LocalDate getStartDate() { return startDate; }
    /** @return the downtime end date */
    public LocalDate getEndDate() { return endDate; }

    private static LocalDate parse(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Downtime " + fieldName + " date is required.");
        }
        try {
            return LocalDate.parse(value.trim(), DateTimeFormatter.ofPattern("dd/MM/uuuu")
                    .withResolverStyle(ResolverStyle.STRICT));
        } catch (DateTimeParseException exception) {
            throw new IllegalArgumentException("Invalid downtime " + fieldName
                    + " date. Use DD/MM/YYYY.", exception);
        }
    }
}
