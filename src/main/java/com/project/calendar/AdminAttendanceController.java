package com.project.calendar;

import com.project.calendar.dto.ParticipantAttendanceRowDto;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/attendance")
@PreAuthorize("hasRole('ADMIN')")
public class AdminAttendanceController {

    private final EventParticipantRepository parts;

    public AdminAttendanceController(EventParticipantRepository parts) {
        this.parts = parts;
    }

    @GetMapping("/users/{userId}")
    @Transactional(readOnly = true)
    public List<ParticipantAttendanceRowDto> historyForUser(@PathVariable String userId) {
        return parts.findAttendanceHistoryForUser(userId);
    }
}
