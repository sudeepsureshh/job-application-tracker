package com.outbox.application.dto;

import com.outbox.application.Channel;
import com.outbox.application.Tier;
import com.outbox.application.WorkMode;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;

/**
 * Backs the "Log application" form.
 *
 * A plain class rather than a record, because Thymeleaf's th:field reads
 * values through JavaBean getters and setters — records do not play well
 * with two-way form binding.
 *
 * The annotations here are the whole reason we added spring-boot-starter-
 * validation: @Valid on the controller method turns every one of these
 * into a field-level error message with no if-statements anywhere.
 */
public class NewApplicationForm {

    @NotBlank(message = "Company name is required")
    @Size(max = 200)
    private String companyName;

    @NotBlank(message = "Role title is required")
    @Size(max = 200)
    private String roleTitle;

    @Size(max = 1000, message = "That link is suspiciously long")
    private String jobUrl;

    private String jobDescription;

    @Size(max = 200)
    private String location;

    private WorkMode workMode;

    @Size(max = 100)
    private String salaryRange;

    @NotNull(message = "Pick where you found this")
    private Channel channel;

    @NotNull
    private Tier tier = Tier.GOOD;

    @PastOrPresent(message = "You cannot have found it in the future")
    private LocalDate dateFound;

    @PastOrPresent(message = "You cannot have applied in the future")
    private LocalDate dateApplied = LocalDate.now();

    private String notes;

    private MultipartFile cv;

    private MultipartFile coverLetter;

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }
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
    public LocalDate getDateFound() { return dateFound; }
    public void setDateFound(LocalDate dateFound) { this.dateFound = dateFound; }
    public LocalDate getDateApplied() { return dateApplied; }
    public void setDateApplied(LocalDate dateApplied) { this.dateApplied = dateApplied; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public MultipartFile getCv() { return cv; }
    public void setCv(MultipartFile cv) { this.cv = cv; }
    public MultipartFile getCoverLetter() { return coverLetter; }
    public void setCoverLetter(MultipartFile coverLetter) { this.coverLetter = coverLetter; }
}
