package com.outbox.application.dto;

import com.outbox.application.ApplicationStatus;
import com.outbox.application.Channel;
import com.outbox.application.Tier;
import com.outbox.application.WorkMode;
import com.outbox.document.Document;
import com.outbox.event.ApplicationEvent;

import java.time.LocalDate;
import java.util.List;

/** Everything the detail drawer needs, loaded in one go. */
public record ApplicationDetail(
        Long id,
        String companyName,
        String companyWebsite,
        String roleTitle,
        String jobUrl,
        String jobDescription,
        String location,
        WorkMode workMode,
        String salaryRange,
        Tier tier,
        Channel channel,
        ApplicationStatus status,
        LocalDate dateFound,
        LocalDate dateApplied,
        Long daysQuiet,
        QuietBand band,
        String notes,
        List<Document> documents,
        List<ApplicationEvent> timeline
) { }
