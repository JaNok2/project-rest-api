package com.project.calendar;

import com.project.calendar.dto.*;
import com.project.notify.NotificationService;
import com.project.notify.NotificationType;
import com.project.user.User;
import com.project.user.UserRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class EventService {

    private final EventRepository events;
    private final EventParticipantRepository parts;
    private final UserRepository users;
    private final NotificationService notify;

    public EventService(EventRepository events, EventParticipantRepository parts, UserRepository users, NotificationService notify) {
        this.events = events; this.parts = parts; this.users = users; this.notify = notify;
    }

    @PersistenceContext private EntityManager em;


    private Instant parseInstant(String s, String field) {
        try { return Instant.parse(s); }
        catch (Exception e) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "invalid_"+field); }
    }

    private void validateWindow(Instant start, Instant end) {
        if (start == null || end == null || !start.isBefore(end))
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "start_must_be_before_end");
    }

    private ResponseStatusException unp(String code) {
        return new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, code);
    }

    private void addEpRef(Event e, String userId, ParticipantRole role, RsvpStatus rsvp) {
        var ep = new EventParticipant();
        ep.setId(new EventParticipantId(e.getId(), userId));
        ep.setEvent(e);
        ep.setUser(em.getReference(User.class, userId));
        ep.setRole(role);
        ep.setRsvpStatus(rsvp);
        ep.setCreatedAt(Instant.now());
        e.getParticipants().add(ep);
    }

    @Transactional(readOnly = true)
    public List<EventResponse> listForUserBetweenDto(String userId, Instant from, Instant to) {
        var list = events.findForUserBetweenFull(userId, from, to);
        return list.stream().map(EventMapper::toDto).toList();
    }

    @Transactional(readOnly = true)
    public EventResponse getDtoOr404(String id) {
        var e = events.findWithParticipantsAndUsersById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "event_not_found"));
        return EventMapper.toDto(e);
    }

    @Transactional
    public EventResponse createDto(String creatorId, EventCreateRequest r) {
        Instant start = parseInstant(r.startAt(), "startAt");
        Instant end   = parseInstant(r.endAt(),   "endAt");
        validateWindow(start, end);

        if (r.title() == null || r.title().isBlank()) throw unp("title_blank");
        if (r.participantIds() == null || r.participantIds().isEmpty()) throw unp("participants_empty");

        Event e = new Event();
        e.setTitle(r.title());
        e.setDescription(r.description());
        e.setCreator(em.getReference(User.class, creatorId)); // ссылка
        e.setStartAt(start);
        e.setEndAt(end);
        e.setRemindBeforeMinutes(r.remindBeforeMinutes());

        var ids = new LinkedHashSet<>(r.participantIds());
        ids.remove(creatorId);

        if (users.findAllById(ids).size() != ids.size()) throw unp("participant_not_found");

        addEpRef(e, creatorId, ParticipantRole.ORGANIZER, RsvpStatus.ACCEPTED);
        for (String uid : ids) addEpRef(e, uid, ParticipantRole.ATTENDEE, RsvpStatus.INVITED);

        events.save(e);

        for (String uid : ids) {
            var u = em.getReference(User.class, uid);
            notify.push(u, NotificationType.EVENT_INVITE, e,
                    "Zaproszenie: " + (e.getTitle()==null?"":e.getTitle()),
                    "Termin: " + e.getStartAt());
        }

        var full = events.findWithParticipantsAndUsersById(e.getId()).orElseThrow();
        return EventMapper.toDto(full);
    }

    @Transactional
    public EventResponse updateMetaDto(String id, EventUpdateRequest r) {
        var e = events.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "event_not_found"));

        boolean changed = false;
        if (r.title() != null && !r.title().isBlank()) {
            e.setTitle(r.title());
            changed = true;
        }
        if (r.description() != null){
            e.setDescription(r.description());
            changed = true;
        }
        if (r.remindBeforeMinutes() != null){
            e.setRemindBeforeMinutes(r.remindBeforeMinutes());
        }

        var full = events.findWithParticipantsAndUsersById(e.getId()).orElseThrow();

        if (changed) {
            for (var ep : full.getParticipants()) {
                if (ep.getRole() == ParticipantRole.ORGANIZER) continue;
                notify.push(ep.getUser(), NotificationType.EVENT_UPDATED, full,
                        "Zmieniono wydarzenie: " + (full.getTitle()==null?"":full.getTitle()),
                        null);
            }
        }

        return EventMapper.toDto(full);
    }

    @Transactional
    public EventResponse rescheduleDto(String id, EventRescheduleRequest r) {
        var e = events.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "event_not_found"));
        Instant start = parseInstant(r.startAt(), "startAt");
        Instant end   = parseInstant(r.endAt(),   "endAt");
        validateWindow(start, end);
        e.setStartAt(start);
        e.setEndAt(end);

        var full = events.findWithParticipantsAndUsersById(e.getId()).orElseThrow();

        for (var ep : full.getParticipants()) {
            if (ep.getRole() == ParticipantRole.ORGANIZER) continue;
            notify.push(ep.getUser(), NotificationType.EVENT_UPDATED, full,
                    "Zmieniono termin: " + (full.getTitle()==null?"":full.getTitle()),
                    "Nowy czas: " + full.getStartAt());
        }

        return EventMapper.toDto(full);
    }

    @Transactional
    public EventResponse setParticipantsDto(String id, List<String> participantIds) {
        var e = events.findWithParticipantsAndUsersById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "event_not_found"));

        var newIds = new LinkedHashSet<>(participantIds);
        newIds.remove(e.getCreator().getId());

        if (users.findAllById(newIds).size() != newIds.size()) throw unp("participant_not_found");

        Set<String> currentIds = e.getParticipants().stream()
                .map(ep -> ep.getUser().getId())
                .collect(Collectors.toSet());

        e.getParticipants().removeIf(ep ->
                !ep.getUser().getId().equals(e.getCreator().getId()) &&
                        !newIds.contains(ep.getUser().getId())
        );

        for (String uid : newIds) {
            if (!currentIds.contains(uid)) addEpRef(e, uid, ParticipantRole.ATTENDEE, RsvpStatus.INVITED);
        }

        boolean hasOrg = e.getParticipants().stream()
                .anyMatch(ep -> ep.getUser().getId().equals(e.getCreator().getId()));
        if (!hasOrg) addEpRef(e, e.getCreator().getId(), ParticipantRole.ORGANIZER, RsvpStatus.ACCEPTED);

        return EventMapper.toDto(e);
    }

    @Transactional
    public EventResponse cancelDto(String id) {
        var e = events.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "event_not_found"));
        e.setStatus(EventStatus.CANCELLED);

        var full = events.findWithParticipantsAndUsersById(e.getId()).orElseThrow();

        for (var ep : e.getParticipants()) {
            if (ep.getRole() == ParticipantRole.ORGANIZER) continue;
            notify.push(ep.getUser(), NotificationType.EVENT_CANCELLED, e,
                    "Wydarzenie anulowane: " + (e.getTitle()==null?"":e.getTitle()),
                    null);
        }

        return EventMapper.toDto(full);
    }

    @Transactional
    public void rsvp(String eventId, String userId, RsvpStatus status) {
        var e = events.findById(eventId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "event_not_found"));
        if (e.getStatus() == EventStatus.CANCELLED)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "event_cancelled");

        var pk = new EventParticipantId(eventId, userId);
        var ep = parts.findById(pk).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.FORBIDDEN, "not_a_participant"));
        ep.setRsvpStatus(status);

        if (!e.getCreator().getId().equals(userId)) {
            notify.push(e.getCreator(), NotificationType.EVENT_UPDATED, e,
                    "Odpowiedź na zaproszenie: " + status,
                    null);
        }
    }
}
