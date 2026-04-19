// src/main/java/com/project/notify/NotificationService.java
package com.project.notify;

import com.project.calendar.Event;
import com.project.calendar.EventRepository;
import com.project.calendar.EventStatus;
import com.project.user.User;
import com.project.user.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class NotificationService {
    private final NotificationRepository repo;
    private final UserRepository users;
    private final EventRepository events;

    public NotificationService(NotificationRepository r, UserRepository u, EventRepository e){
        this.repo=r; this.users=u; this.events=e;
    }

    @Transactional
    public void push(User user, NotificationType type, Event event, String title, String body) {
        Notification n = new Notification();
        n.setUser(user);
        n.setType(type);
        n.setEvent(event);
        n.setTitle(title);
        n.setBody(body);
        repo.save(n);
    }


    @Scheduled(fixedDelay = 60_000L)
    @Transactional
    public void createDueReminders() {
        List<Object[]> due = events.findParticipantsDueToRemind();
        Instant now = Instant.now();

        for (Object[] row : due) {
            String userId  = (String) row[0];
            String eventId = (String) row[1];
            User u = users.findById(userId).orElse(null);
            Event e = events.findById(eventId).orElse(null);
            if (u == null || e == null) continue;

            String when = e.getStartAt().toString();
            push(u, NotificationType.EVENT_REMINDER, e,
                    "Przypomnienie: " + e.getTitle(),
                    "Spotkanie o " + when + " | " + (e.getDescription()==null?"":e.getDescription()));

            events.markParticipantNotified(eventId, userId, now);
        }
    }
}
