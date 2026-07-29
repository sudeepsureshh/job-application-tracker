package com.outbox.application.dto;

import com.outbox.application.Tier;

/** The chips above the ledger. Parsed from a ?filter= query parameter. */
public enum LedgerFilter {
    ALL, DREAM, GOOD, MEH, CHASE, LIVE;

    public static LedgerFilter parse(String raw) {
        if (raw == null || raw.isBlank()) return ALL;
        try {
            return valueOf(raw.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return ALL;   // an unknown filter shows everything rather than erroring
        }
    }

    public Tier asTier() {
        return switch (this) {
            case DREAM -> Tier.DREAM;
            case GOOD  -> Tier.GOOD;
            case MEH   -> Tier.MEH;
            default    -> null;
        };
    }
}
