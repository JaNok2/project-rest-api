package com.project.calendar;

import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;

// composite key for event_participants (event_id + user_id)
@Embeddable
public class EventParticipantId implements Serializable {
    private String eventId;
    private String userId;

    public EventParticipantId() {}
    public EventParticipantId(String eventId, String userId) {
        this.eventId = eventId; this.userId = userId;
    }

    public String getEventId() { return eventId; }
    public String getUserId() { return userId; }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof EventParticipantId that)) return false;
        return Objects.equals(eventId, that.eventId) && Objects.equals(userId, that.userId);
    }
    @Override public int hashCode() { return Objects.hash(eventId, userId); }

    public void setEventId(String eventId) {
        this.eventId = eventId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }
}
