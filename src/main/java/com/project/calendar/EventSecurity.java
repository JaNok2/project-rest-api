package com.project.calendar;

import com.project.user.UserRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

// security helper used in @PreAuthorize expressions
@Component
public class EventSecurity {
    private final EventRepository events;
    private final UserRepository users;

    public EventSecurity(EventRepository events, UserRepository users) {
        this.events = events; this.users = users;
    }

    // checks if the current authenticated user is the creator of the event
    public boolean isCreator(String eventId) {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) return false;
        var u = users.findByLoginIgnoreCase(auth.getName()).orElse(null);
        if (u == null) return false;
        return events.existsByIdAndCreator_Id(eventId, u.getId());
    }
}
