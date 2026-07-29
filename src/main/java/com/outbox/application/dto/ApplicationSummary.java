package com.outbox.application.dto;

import com.outbox.application.ApplicationStatus;
import com.outbox.application.Channel;
import com.outbox.application.Tier;

/** One row of the ledger. Flat and pre-computed so templates stay dumb. */
public record ApplicationSummary(
        Long id,
        String companyName,
        String roleTitle,
        String location,
        Tier tier,
        Channel channel,
        ApplicationStatus status,
        Long daysQuiet,
        QuietBand band,
        boolean live,
        String cvFilename,
        boolean hasCoverLetter
) {

    /** Widest point of the decay line, in days. */
    public static final int TRACK_MAX_DAYS = 32;

    /**
     * Where this row sits on the decay line, 0-100. Computed here rather
     * than in the template because Thymeleaf arithmetic is miserable to
     * read and impossible to unit test.
     */
    public double trackPercent() {
        long d = daysQuiet == null ? 0 : Math.min(daysQuiet, TRACK_MAX_DAYS);
        return d * 100.0 / TRACK_MAX_DAYS;
    }

    public double barPercent() {
        return trackPercent();
    }
}
