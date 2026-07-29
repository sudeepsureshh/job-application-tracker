package com.outbox.application;

import com.outbox.company.Company;
import com.outbox.user.User;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Named JobApplication rather than Application to avoid confusion with
 * OutboxApplication and Spring's own Application* types.
 */
@Entity
@Table(name = "applications")
public class JobApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // LAZY on every @ManyToOne. The JPA default is EAGER, which quietly
    // issues an extra query every time you load an application — and a
    // hundred of them when you load the ledger.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @NotBlank
    @Size(max = 200)
    @Column(name = "role_title", nullable = false, length = 200)
    private String roleTitle;

    @Size(max = 1000)
    @Column(name = "job_url", length = 1000)
    private String jobUrl;

    /** Full posting text, captured the day you applied. */
    @Column(name = "job_description", columnDefinition = "text")
    private String jobDescription;

    @Size(max = 200)
    @Column(length = 200)
    private String location;

    @Enumerated(EnumType.STRING)
    @Column(name = "work_mode", length = 20)
    private WorkMode workMode;

    @Size(max = 100)
    @Column(name = "salary_range", length = 100)
    private String salaryRange;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Channel channel;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Tier tier = Tier.GOOD;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "current_status", nullable = false, length = 30)
    private ApplicationStatus currentStatus = ApplicationStatus.APPLIED;

    @Column(name = "date_found")
    private LocalDate dateFound;

    @Column(name = "date_applied")
    private LocalDate dateApplied;

    @Column(name = "follow_up_date")
    private LocalDate followUpDate;

    @Column(columnDefinition = "text")
    private String notes;

    @Column(name = "created_at", insertable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private Instant updatedAt;

    protected JobApplication() { }

    public JobApplication(User user, Company company, String roleTitle, Channel channel) {
        this.user = user;
        this.company = company;
        this.roleTitle = roleTitle;
        this.channel = channel;
    }

    /**
     * Derived, never stored. This is the number the dashboard's decay
     * line is built from — computing it on read means it can never go
     * stale, and there is no nightly job to get wrong.
     */
    @Transient
    public Long getDaysQuiet() {
        if (dateApplied == null) return null;
        return ChronoUnit.DAYS.between(dateApplied, LocalDate.now());
    }

    public Long getId() { return id; }
    public User getUser() { return user; }
    public Company getCompany() { return company; }
    public void setCompany(Company company) { this.company = company; }
    public String getRoleTitle() { return roleTitle; }
    public void setRoleTitle(String roleTitle) { this.roleTitle = roleTitle; }
    public String getJobUrl() { return jobUrl; }
    public void setJobUrl(String jobUrl) { this.jobUrl = jobUrl; }
    public String getJobDescription() { return jobDescription; }
    public void setJobDescription(String jobDescription) { this.jobDescription = jobDescription; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public WorkMode getWorkMode() { return workMode; }
    public void setWorkMode(WorkMode workMode) { this.workMode = workMode; }
    public String getSalaryRange() { return salaryRange; }
    public void setSalaryRange(String salaryRange) { this.salaryRange = salaryRange; }
    public Channel getChannel() { return channel; }
    public void setChannel(Channel channel) { this.channel = channel; }
    public Tier getTier() { return tier; }
    public void setTier(Tier tier) { this.tier = tier; }
    public ApplicationStatus getCurrentStatus() { return currentStatus; }
    public void setCurrentStatus(ApplicationStatus currentStatus) { this.currentStatus = currentStatus; }
    public LocalDate getDateFound() { return dateFound; }
    public void setDateFound(LocalDate dateFound) { this.dateFound = dateFound; }
    public LocalDate getDateApplied() { return dateApplied; }
    public void setDateApplied(LocalDate dateApplied) { this.dateApplied = dateApplied; }
    public LocalDate getFollowUpDate() { return followUpDate; }
    public void setFollowUpDate(LocalDate followUpDate) { this.followUpDate = followUpDate; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
