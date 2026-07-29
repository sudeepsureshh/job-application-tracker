package com.outbox.event;

import com.outbox.application.JobApplication;
import jakarta.persistence.*;

import java.time.Instant;
import java.time.LocalDate;

/**
 * One line of history. current_status on the application is the fast
 * filter; this table is the record behind it, and the only thing that
 * can ever answer "how long does each channel take to reply?".
 */
@Entity
@Table(name = "application_events")
public class ApplicationEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "application_id", nullable = false)
    private JobApplication application;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false, length = 30)
    private EventType eventType;

    @Column(name = "event_date", nullable = false)
    private LocalDate eventDate;

    @Column(columnDefinition = "text")
    private String notes;

    @Column(name = "created_at", insertable = false, updatable = false)
    private Instant createdAt;

    protected ApplicationEvent() { }

    public ApplicationEvent(JobApplication application, EventType type, LocalDate date, String notes) {
        this.application = application;
        this.eventType = type;
        this.eventDate = date;
        this.notes = notes;
    }

    public Long getId() { return id; }
    public JobApplication getApplication() { return application; }
    public EventType getEventType() { return eventType; }
    public LocalDate getEventDate() { return eventDate; }
    public String getNotes() { return notes; }
    public Instant getCreatedAt() { return createdAt; }
}
