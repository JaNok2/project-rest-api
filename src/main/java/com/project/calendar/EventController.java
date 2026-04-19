package com.project.calendar;

import com.project.calendar.dto.*;
import com.project.user.UserRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/calendar/events")
public class EventController {

    private final EventService svc;
    private final UserRepository users;

    public EventController(EventService svc, UserRepository users) {
        this.svc = svc; this.users = users;
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public List<EventResponse> list(@RequestParam String from,
                                    @RequestParam String to,
                                    Authentication auth) {
        var u = users.findByLoginIgnoreCase(auth.getName()).orElseThrow();
        return svc.listForUserBetweenDto(u.getId(), Instant.parse(from), Instant.parse(to));
    }

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<EventResponse> create(@RequestBody @Valid EventCreateRequest r, Authentication auth) {
        var creatorId = users.findByLoginIgnoreCase(auth.getName()).orElseThrow().getId();
        var dto = svc.createDto(creatorId, r);
        return ResponseEntity.status(HttpStatus.CREATED).body(dto);
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public EventResponse get(@PathVariable String id) {
        return svc.getDtoOr404(id);
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or @eventSecurity.isCreator(#id)")
    public EventResponse update(@PathVariable String id, @RequestBody @Valid EventUpdateRequest r) {
        return svc.updateMetaDto(id, r);
    }

    @PatchMapping("/{id}/time")
    @PreAuthorize("hasRole('ADMIN') or @eventSecurity.isCreator(#id)")
    public EventResponse reschedule(@PathVariable String id, @RequestBody @Valid EventRescheduleRequest r) {
        return svc.rescheduleDto(id, r);
    }

    @PutMapping("/{id}/participants")
    @PreAuthorize("hasRole('ADMIN') or @eventSecurity.isCreator(#id)")
    public EventResponse setParticipants(@PathVariable String id, @RequestBody @Valid ParticipantsSetRequest r) {
        return svc.setParticipantsDto(id, r.participantIds());
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasRole('ADMIN') or @eventSecurity.isCreator(#id)")
    public EventResponse cancel(@PathVariable String id) {
        return svc.cancelDto(id);
    }

    @PostMapping("/{id}/rsvp")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> rsvp(@PathVariable String id,
                                     @RequestBody @Valid RsvpRequest r,
                                     Authentication auth) {
        var me = users.findByLoginIgnoreCase(auth.getName()).orElseThrow();
        svc.rsvp(id, me.getId(), r.status());
        return ResponseEntity.noContent().build();
    }
}
