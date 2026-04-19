package com.project.calendar;

import com.project.user.User;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "events")
public class Event {
    @Id private String id;
    @Column(nullable=false, length=200) private String title;
    @Column(columnDefinition="TEXT") private String description;

    @ManyToOne(optional=false, fetch=FetchType.LAZY) @JoinColumn(name="creator_id")
    private User creator;

    @Column(nullable=false) private Instant startAt;
    @Column(nullable=false) private Instant endAt;

    @Enumerated(EnumType.STRING) @Column(nullable=false)
    private EventStatus status = EventStatus.ACTIVE;

    private Integer remindBeforeMinutes;

    @Column(nullable=false) private Instant createdAt;
    @Column(nullable=false) private Instant updatedAt;

    @OneToMany(mappedBy="event", cascade=CascadeType.ALL, orphanRemoval=true)
    private Set<EventParticipant> participants = new HashSet<>();

    @PrePersist void preP() { if (id == null) id = UUID.randomUUID().toString(); createdAt = updatedAt = Instant.now(); }
    @PreUpdate  void preU() { updatedAt = Instant.now(); }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public User getCreator() {
        return creator;
    }

    public void setCreator(User creator) {
        this.creator = creator;
    }

    public Instant getStartAt() {
        return startAt;
    }

    public void setStartAt(Instant startAt) {
        this.startAt = startAt;
    }

    public Instant getEndAt() {
        return endAt;
    }

    public void setEndAt(Instant endAt) {
        this.endAt = endAt;
    }

    public EventStatus getStatus() {
        return status;
    }

    public void setStatus(EventStatus status) {
        this.status = status;
    }

    public Integer getRemindBeforeMinutes() {
        return remindBeforeMinutes;
    }

    public void setRemindBeforeMinutes(Integer remindBeforeMinutes) {
        this.remindBeforeMinutes = remindBeforeMinutes;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Set<EventParticipant> getParticipants() {
        return participants;
    }

    public void setParticipants(Set<EventParticipant> participants) {
        this.participants = participants;
    }
}
