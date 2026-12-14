package com.ictuniversity.busmanagement.group2.service;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** Carries field-specific validation errors. */
public class ValidationResult {
    private final boolean valid;
    private final Map<String, String> fieldErrors;

    private ValidationResult(boolean valid, Map<String, String> fieldErrors) {
        this.valid = valid;
        this.fieldErrors = Collections.unmodifiableMap(new LinkedHashMap<>(fieldErrors));
    }

    /**
     * Creates a passing {@link ValidationResult} with no field errors.
     *
     * @return valid result instance
     */
    public static ValidationResult valid() {
        return new ValidationResult(true, Collections.emptyMap());
    }

    /**
     * Creates a failing {@link ValidationResult} with the given field errors.
     *
     * @param fieldErrors map of field name to error message
     * @return invalid result instance
     */
    public static ValidationResult invalid(Map<String, String> fieldErrors) {
        return new ValidationResult(false, fieldErrors == null
                ? Collections.emptyMap() : fieldErrors);
    }

    /** @return {@code true} if validation passed */
    public boolean isValid() { return valid; }
    /** @return unmodifiable map of field names to error messages */
    public Map<String, String> getFieldErrors() { return fieldErrors; }

    /**
     * Returns a single combined summary of all validation errors.
     *
     * @return combined error string, or {@code "Validation passed."} if valid
     */
    public String getCombinedMessage() {
        if (valid) return "Validation passed.";
        StringBuilder message = new StringBuilder();
        for (Map.Entry<String, String> error : fieldErrors.entrySet()) {
            if (message.length() > 0) message.append("; ");
            message.append(error.getKey()).append(": ").append(error.getValue());
        }
        return message.toString();
    }
}
