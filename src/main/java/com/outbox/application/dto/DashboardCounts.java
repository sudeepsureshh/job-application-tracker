package com.outbox.application.dto;

/** The four numbers across the top of the page. */
public record DashboardCounts(
        long live,
        long chaseDue,
        long replied,
        long sentThisWeek
) { }
