package com.outbox.application;

/**
 * These values must stay in step with the matching CHECK constraint in
 * the Flyway migration. Adding one means writing a new V__ file too.
 */
public enum ApplicationStatus {
    DRAFT,
    APPLIED,
    ACKNOWLEDGED,
    IN_CONVERSATION,
    INTERVIEWING,
    OFFER,
    REJECTED,
    WITHDRAWN,
    NO_RESPONSE;

    /** Human-readable label for form dropdowns and templates. */
    public String label() {
        return switch (this) {
            case DRAFT -> "Draft";
            case APPLIED -> "Applied";
            case ACKNOWLEDGED -> "Acknowledged";
            case IN_CONVERSATION -> "In conversation";
            case INTERVIEWING -> "Interviewing";
            case OFFER -> "Offer";
            case REJECTED -> "Rejected";
            case WITHDRAWN -> "Withdrawn";
            case NO_RESPONSE -> "No response";
        };
    }
}
