package com.ictuniversity.busmanagement.group2.domain;

/** Verification source and date for a data value. */
public class VerificationInfo {
    private String source;
    private String verificationDate;

    /**
     * Creates a new {@link VerificationInfo} instance.
     *
     * @param source the source of the verified information
     * @param verificationDate the date of verification
     */
    public VerificationInfo(String source, String verificationDate) {
        this.source = normalize(source);
        this.verificationDate = normalize(verificationDate);
    }

    /** @return the verification source */
    public String getSource() { return source; }
    /** @return the verification date string */
    public String getVerificationDate() { return verificationDate; }

    private static String normalize(String value) {
        return value == null ? "" : value.trim();
    }
}
