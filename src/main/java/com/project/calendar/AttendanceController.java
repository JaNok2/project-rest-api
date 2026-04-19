package com.project.calendar;

import com.project.calendar.dto.AttendanceBulkRequest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/calendar/events/{eventId}/attendance")
public class AttendanceController {

    private final EventParticipantRepository repo;

    public AttendanceController(EventParticipantRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    @Transactional(readOnly = true)
    public List<AttendanceRowDto> list(@PathVariable String eventId) {
        // важно: method with join fetch user
        return repo.findByEventIdWithUser(eventId).stream()
                .map(AttendanceRowDto::from)
                .toList();
    }

    @PostMapping("/{userId}")
    @Transactional
    public AttendanceRowDto mark(@PathVariable String eventId,
                                 @PathVariable String userId,
                                 @RequestParam AttendanceStatus status) {

        EventParticipant ep = repo.findByEventIdAndUserIdWithUser(eventId, userId)
                .orElseThrow(() -> new RuntimeException("user is not assigned to this event"));

        String login = ep.getUser().getLogin();

        ep.setAttendanceStatus(status);
        ep.setAttendanceMarkedAt(Instant.now());

        repo.save(ep);

        AttendanceRowDto dto = new AttendanceRowDto();
        dto.userId = userId;
        dto.login = login;
        dto.role = ep.getRole();
        dto.rsvpStatus = ep.getRsvpStatus();
        dto.attendanceStatus = ep.getAttendanceStatus();
        dto.attendanceMarkedAt = ep.getAttendanceMarkedAt();
        return dto;
    }

    @PostMapping("/bulk/all")
    @Transactional
    public List<AttendanceRowDto> markAll(@PathVariable String eventId,
                                          @RequestParam AttendanceStatus status,
                                          @RequestParam(defaultValue = "false") boolean includeOrganizer) {

        repo.updateAttendanceForAll(eventId, status, Instant.now(), includeOrganizer);
        return list(eventId);
    }

    @PostMapping("/bulk/users")
    @Transactional
    public List<AttendanceRowDto> markUsers(@PathVariable String eventId,
                                            @RequestParam AttendanceStatus status,
                                            @RequestBody AttendanceBulkRequest body) {

        if (body == null || body.userIds == null || body.userIds.isEmpty()) {
            return list(eventId);
        }
        repo.updateAttendanceForUsers(eventId, body.userIds, status, Instant.now());
        return list(eventId);
    }
}
