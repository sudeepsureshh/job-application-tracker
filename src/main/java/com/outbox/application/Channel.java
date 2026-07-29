package com.outbox.application;

/**
 * These values must stay in step with the matching CHECK constraint in
 * the Flyway migration. Adding one means writing a new V__ file too.
 */
public enum Channel {
    LINKEDIN,
    INDEED,
    COMPANY_SITE,
    AGENCY,
    COLD_EMAIL,
    REFERRAL,
    OTHER;

    /** Human-readable label for form dropdowns and templates. */
    public String label() {
        return switch (this) {
            case LINKEDIN -> "LinkedIn";
            case INDEED -> "Indeed";
            case COMPANY_SITE -> "Company site";
            case AGENCY -> "Agency";
            case COLD_EMAIL -> "Cold email";
            case REFERRAL -> "Referral";
            case OTHER -> "Other";
        };
    }
}
