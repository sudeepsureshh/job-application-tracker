package com.outbox.event;

/** Must match ck_events_type in the Flyway migration. */
public enum EventType {
    FOUND,
    APPLIED,
    FOLLOW_UP_SENT,
    REPLY_RECEIVED,
    ACKNOWLEDGED,
    INTERVIEW_SCHEDULED,
    INTERVIEW_HELD,
    OFFER,
    REJECTED,
    WITHDRAWN,
    NOTE;

    /** Human-readable label for the timeline. */
    public String label() {
        return switch (this) {
            case FOUND               -> "Found";
            case APPLIED             -> "Applied";
            case FOLLOW_UP_SENT      -> "Follow-up sent";
            case REPLY_RECEIVED      -> "Reply received";
            case ACKNOWLEDGED        -> "Acknowledged";
            case INTERVIEW_SCHEDULED -> "Interview scheduled";
            case INTERVIEW_HELD      -> "Interview held";
            case OFFER               -> "Offer";
            case REJECTED            -> "Rejected";
            case WITHDRAWN           -> "Withdrawn";
            case NOTE                -> "Note";
        };
    }
}
