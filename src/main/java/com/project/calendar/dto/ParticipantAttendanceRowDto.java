package com.project.calendar.dto;

import com.project.calendar.AttendanceStatus;
import com.project.calendar.EventStatus;

import java.time.Instant;

/**
 * One row for "attendance history" of a single participant across events.
 */
public class ParticipantAttendanceRowDto {

    public String eventId;
    public String title;
    public Instant startAt;
    public Instant endAt;
    public EventStatus eventStatus;

    public AttendanceStatus attendanceStatus;
    public Instant attendanceMarkedAt;

    public ParticipantAttendanceRowDto(
            String eventId,
            String title,
            Instant startAt,
            Instant endAt,
            EventStatus eventStatus,
            AttendanceStatus attendanceStatus,
            Instant attendanceMarkedAt
    ) {
        this.eventId = eventId;
        this.title = title;
        this.startAt = startAt;
        this.endAt = endAt;
        this.eventStatus = eventStatus;
        this.attendanceStatus = attendanceStatus;
        this.attendanceMarkedAt = attendanceMarkedAt;
    }
}
