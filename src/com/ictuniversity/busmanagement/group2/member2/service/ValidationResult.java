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

    public static ValidationResult valid() {
        return new ValidationResult(true, Collections.emptyMap());
    }

    public static ValidationResult invalid(Map<String, String> fieldErrors) {
        return new ValidationResult(false, fieldErrors == null
                ? Collections.emptyMap() : fieldErrors);
    }

    public boolean isValid() { return valid; }
    public Map<String, String> getFieldErrors() { return fieldErrors; }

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
