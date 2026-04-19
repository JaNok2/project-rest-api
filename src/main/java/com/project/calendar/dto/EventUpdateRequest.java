package com.project.calendar.dto;

// request DTO for updating non-time fields
public record EventUpdateRequest(
        String title,
        String description,
        Integer remindBeforeMinutes
) {}

