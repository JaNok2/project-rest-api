package com.project.calendar.dto;

import com.project.calendar.EventStatus;

import java.util.List;

// response DTO for an event
public record EventResponse(
        String id, String title, String description,
        String startAt, String endAt,
        EventStatus status,
        Integer remindBeforeMinutes,
        SimpleUser creator,
        List<EventParticipantDto> participants,
        String createdAt, String updatedAt
) {
    // minimal user projection used in responses
    public record SimpleUser(String id, String login) {}
}
