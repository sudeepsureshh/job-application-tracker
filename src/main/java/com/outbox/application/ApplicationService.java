package com.outbox.application;

import com.outbox.application.dto.*;
import com.outbox.common.NotFoundException;
import com.outbox.company.Company;
import com.outbox.company.CompanyRepository;
import com.outbox.document.DocType;
import com.outbox.document.Document;
import com.outbox.document.DocumentRepository;
import com.outbox.document.DocumentService;
import com.outbox.event.ApplicationEvent;
import com.outbox.event.ApplicationEventRepository;
import com.outbox.event.EventType;
import com.outbox.user.CurrentUser;
import com.outbox.user.User;
import com.outbox.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ApplicationService {

    /** Statuses that still count as "in the air". */
    static final Set<ApplicationStatus> LIVE = EnumSet.of(
            ApplicationStatus.APPLIED,
            ApplicationStatus.ACKNOWLEDGED,
            ApplicationStatus.IN_CONVERSATION,
            ApplicationStatus.INTERVIEWING);

    private final JobApplicationRepository applications;
    private final CompanyRepository companies;
    private final DocumentRepository documents;
    private final ApplicationEventRepository events;
    private final DocumentService documentService;
    private final CurrentUser currentUser;
    private final UserRepository users;

    public ApplicationService(JobApplicationRepository applications,
                              CompanyRepository companies,
                              DocumentRepository documents,
                              ApplicationEventRepository events,
                              DocumentService documentService,
                              CurrentUser currentUser,
                              UserRepository users) {
        this.applications = applications;
        this.companies = companies;
        this.documents = documents;
        this.events = events;
        this.documentService = documentService;
        this.currentUser = currentUser;
        this.users = users;
    }

    // ── reading ─────────────────────────────────────────────

    @Transactional(readOnly = true)
    public List<ApplicationSummary> ledger(LedgerFilter filter) {
        Long me = currentUser.id();
        List<JobApplication> rows = switch (filter) {
            case ALL   -> applications.findAllForLedger(me);
            case LIVE, CHASE -> applications.findByStatusesForLedger(me, LIVE);
            case DREAM, GOOD, MEH -> applications.findByTierForLedger(me, filter.asTier());
        };

        List<ApplicationSummary> summaries = withDocuments(rows);

        // CHASE cannot be a SQL filter without duplicating the day-window
        // arithmetic that already lives in QuietBand. Filtering here keeps
        // that rule in exactly one place.
        return filter == LedgerFilter.CHASE
                ? summaries.stream().filter(s -> s.band() == QuietBand.CHASE).toList()
                : summaries;
    }

    @Transactional(readOnly = true)
    public DashboardCounts counts() {
        Long me = currentUser.id();
        long live = applications.countByUserIdAndCurrentStatusIn(me, LIVE);
        long chase = ledger(LedgerFilter.CHASE).size();
        long replied = applications.countByUserIdAndCurrentStatusIn(me, EnumSet.of(
                ApplicationStatus.IN_CONVERSATION, ApplicationStatus.INTERVIEWING,
                ApplicationStatus.OFFER, ApplicationStatus.ACKNOWLEDGED));
        long week = applications.countByUserIdAndDateAppliedGreaterThanEqual(
                me, LocalDate.now().minusDays(7));
        return new DashboardCounts(live, chase, replied, week);
    }

    @Transactional(readOnly = true)
    public ApplicationDetail detail(Long id) {
        // Not-found rather than forbidden when it belongs to someone else:
        // a 403 confirms the record exists, which is itself a leak.
        JobApplication a = applications.findByIdForUser(id, currentUser.id())
                .orElseThrow(() -> new NotFoundException("No application with id " + id));

        return new ApplicationDetail(
                a.getId(),
                a.getCompany().getName(),
                a.getCompany().getWebsite(),
                a.getRoleTitle(),
                a.getJobUrl(),
                a.getJobDescription(),
                a.getLocation(),
                a.getWorkMode(),
                a.getSalaryRange(),
                a.getTier(),
                a.getChannel(),
                a.getCurrentStatus(),
                a.getDateFound(),
                a.getDateApplied(),
                a.getDaysQuiet(),
                QuietBand.of(a.getDaysQuiet()),
                a.getNotes(),
                documents.findByApplicationIdOrderByDocTypeAsc(id),
                events.findByApplicationIdOrderByEventDateDescIdDesc(id));
    }

    // ── writing ─────────────────────────────────────────────

    /**
     * Creates the application, attaches whichever files were supplied, and
     * writes the opening events — all in one transaction. If the CV upload
     * fails validation halfway through, the application row is rolled back
     * too and DocumentService's rollback hook removes the orphaned bytes.
     * You never end up with half a record.
     */
    @Transactional
    public Long create(NewApplicationForm form) {
        User me = users.getReferenceById(currentUser.id());
        Company company = findOrCreateCompany(me, form.getCompanyName());

        JobApplication a = new JobApplication(me, company, form.getRoleTitle().trim(), form.getChannel());
        a.setJobUrl(blankToNull(form.getJobUrl()));
        a.setJobDescription(blankToNull(form.getJobDescription()));
        a.setLocation(blankToNull(form.getLocation()));
        a.setWorkMode(form.getWorkMode());
        a.setSalaryRange(blankToNull(form.getSalaryRange()));
        a.setTier(form.getTier());
        a.setDateFound(form.getDateFound());
        a.setDateApplied(form.getDateApplied());
        a.setNotes(blankToNull(form.getNotes()));
        a.setCurrentStatus(form.getDateApplied() == null
                ? ApplicationStatus.DRAFT : ApplicationStatus.APPLIED);

        applications.save(a);

        attachIfPresent(a.getId(), DocType.CV, form.getCv());
        attachIfPresent(a.getId(), DocType.COVER_LETTER, form.getCoverLetter());

        if (a.getDateFound() != null) {
            events.save(new ApplicationEvent(a, EventType.FOUND, a.getDateFound(), null));
        }
        if (a.getDateApplied() != null) {
            events.save(new ApplicationEvent(a, EventType.APPLIED, a.getDateApplied(),
                    form.getCoverLetter() != null && !form.getCoverLetter().isEmpty()
                            ? "CV and cover letter sent." : null));
        }

        return a.getId();
    }

    @Transactional
    public void changeStatus(Long id, ApplicationStatus status, String note) {
        JobApplication a = applications.findByIdForUser(id, currentUser.id())
                .orElseThrow(() -> new NotFoundException("No application with id " + id));
        a.setCurrentStatus(status);
        events.save(new ApplicationEvent(a, eventFor(status), LocalDate.now(), blankToNull(note)));
    }

    // ── helpers ─────────────────────────────────────────────

    private Company findOrCreateCompany(User owner, String rawName) {
        String name = rawName.trim();
        // Two simultaneous requests could both miss and both insert. The
        // unique index on lower(name) is what actually guarantees this;
        // with one user it will never come up.
        return companies.findByUserIdAndNameIgnoreCase(owner.getId(), name)
                .orElseGet(() -> companies.save(new Company(owner, name)));
    }

    private void attachIfPresent(Long applicationId, DocType type, MultipartFile file) {
        if (file != null && !file.isEmpty()) {
            documentService.attach(applicationId, type, file);
        }
    }

    /**
     * Loads every document for the listed applications in one query and
     * groups them in memory — again to avoid firing a query per row.
     */
    private List<ApplicationSummary> withDocuments(List<JobApplication> rows) {
        List<Long> ids = rows.stream().map(JobApplication::getId).toList();
        Map<Long, List<Document>> byApplication = ids.isEmpty()
                ? Map.of()
                : documents.findByApplicationIdIn(ids).stream()
                    .collect(Collectors.groupingBy(d -> d.getApplication().getId()));

        return rows.stream().map(a -> {
            List<Document> docs = byApplication.getOrDefault(a.getId(), List.of());
            String cv = docs.stream()
                    .filter(d -> d.getDocType() == DocType.CV)
                    .map(Document::getOriginalFilename)
                    .findFirst().orElse(null);
            boolean letter = docs.stream().anyMatch(d -> d.getDocType() == DocType.COVER_LETTER);
            Long quiet = a.getDaysQuiet();

            return new ApplicationSummary(
                    a.getId(),
                    a.getCompany().getName(),
                    a.getRoleTitle(),
                    a.getLocation(),
                    a.getTier(),
                    a.getChannel(),
                    a.getCurrentStatus(),
                    quiet,
                    QuietBand.of(quiet),
                    LIVE.contains(a.getCurrentStatus()),
                    cv,
                    letter);
        }).toList();
    }

    private EventType eventFor(ApplicationStatus status) {
        return switch (status) {
            case ACKNOWLEDGED    -> EventType.ACKNOWLEDGED;
            case IN_CONVERSATION -> EventType.REPLY_RECEIVED;
            case INTERVIEWING    -> EventType.INTERVIEW_SCHEDULED;
            case OFFER           -> EventType.OFFER;
            case REJECTED        -> EventType.REJECTED;
            case WITHDRAWN       -> EventType.WITHDRAWN;
            default              -> EventType.NOTE;
        };
    }

    private String blankToNull(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }
}
