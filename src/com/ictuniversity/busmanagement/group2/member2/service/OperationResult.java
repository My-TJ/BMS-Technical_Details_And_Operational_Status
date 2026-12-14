package com.ictuniversity.busmanagement.group2.service;

/** Carries a service success/failure result and user-facing message. */
public class OperationResult {
    private final boolean successful;
    private final String message;

    private OperationResult(boolean successful, String message) {
        this.successful = successful;
        this.message = message;
    }

    /**
     * Creates a successful {@link OperationResult}.
     *
     * @param message user-facing success message
     * @return successful result instance
     */
    public static OperationResult success(String message) {
        return new OperationResult(true, message);
    }

    /**
     * Creates a failed {@link OperationResult}.
     *
     * @param message user-facing error message
     * @return failed result instance
     */
    public static OperationResult failure(String message) {
        return new OperationResult(false, message);
    }

    /** @return {@code true} if the operation succeeded */
    public boolean isSuccessful() { return successful; }
    /** @return the user-facing result message */
    public String getMessage() { return message; }
}
