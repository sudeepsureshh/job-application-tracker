package com.outbox.document;

public enum DocType {
    CV,
    COVER_LETTER,
    PORTFOLIO,
    OTHER;

    /** CV and cover letter are capped at one per application by a partial unique index. */
    public boolean isSingleton() {
        return this == CV || this == COVER_LETTER;
    }
}
