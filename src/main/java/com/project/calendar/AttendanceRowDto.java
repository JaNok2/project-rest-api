package com.project.calendar;

import java.time.Instant;

public class AttendanceRowDto {
    public String userId;
    public String login;
    public ParticipantRole role;
    public RsvpStatus rsvpStatus;

    public AttendanceStatus attendanceStatus;
    public Instant attendanceMarkedAt;

    public static AttendanceRowDto from(EventParticipant ep) {
        AttendanceRowDto dto = new AttendanceRowDto();
        dto.userId = ep.getUser().getId();
        dto.login = ep.getUser().getLogin(); // requires fetch join in repository
        dto.role = ep.getRole();
        dto.rsvpStatus = ep.getRsvpStatus();
        dto.attendanceStatus = ep.getAttendanceStatus();
        dto.attendanceMarkedAt = ep.getAttendanceMarkedAt();
        return dto;
    }
}
