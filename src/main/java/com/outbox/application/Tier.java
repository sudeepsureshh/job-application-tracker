package com.outbox.application;

/**
 * These values must stay in step with the matching CHECK constraint in
 * the Flyway migration. Adding one means writing a new V__ file too.
 */
public enum Tier {
    DREAM,
    GOOD,
    MEH;

    /** Human-readable label for form dropdowns and templates. */
    public String label() {
        return switch (this) {
            case DREAM -> "Dream";
            case GOOD -> "Good";
            case MEH -> "Meh";
        };
    }
}
