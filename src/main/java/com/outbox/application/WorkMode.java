package com.outbox.application;

/**
 * These values must stay in step with the matching CHECK constraint in
 * the Flyway migration. Adding one means writing a new V__ file too.
 */
public enum WorkMode {
    REMOTE,
    HYBRID,
    ONSITE;

    /** Human-readable label for form dropdowns and templates. */
    public String label() {
        return switch (this) {
            case REMOTE -> "Remote";
            case HYBRID -> "Hybrid";
            case ONSITE -> "On-site";
        };
    }
}
