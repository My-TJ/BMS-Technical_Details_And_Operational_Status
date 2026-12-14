package com.ictuniversity.busmanagement.group2.domain;

/** Verification source and date for a data value. */
public class VerificationInfo {
    private String source;
    private String verificationDate;

    public VerificationInfo(String source, String verificationDate) {
        this.source = normalize(source);
        this.verificationDate = normalize(verificationDate);
    }

    public String getSource() { return source; }
    public String getVerificationDate() { return verificationDate; }

    private static String normalize(String value) {
        return value == null ? "" : value.trim();
    }
}
