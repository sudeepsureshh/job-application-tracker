package com.outbox.application.dto;

/**
 * How long an application has been silent. The thresholds live here and
 * nowhere else — the dashboard's decay line, the row colours and the
 * "chase due" filter all read from this one place.
 */
public enum QuietBand {
    FRESH,   // under a week
    CHASE,   // 7-14 days: the window where a nudge still works
    COLD;    // 15+ days

    public static final int CHASE_FROM = 7;
    public static final int COLD_FROM  = 15;

    public static QuietBand of(Long daysQuiet) {
        if (daysQuiet == null || daysQuiet < CHASE_FROM) return FRESH;
        return daysQuiet < COLD_FROM ? CHASE : COLD;
    }
}
