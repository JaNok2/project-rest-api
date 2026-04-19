package com.project.calendar.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

// request DTO for creating an event
public record EventCreateRequest(
        @NotBlank @Size(max = 200) String title,
        String description,
        @NotBlank String startAt, // ISO-8601 instant string, e.g. 2025-09-01T10:00:00Z
        @NotBlank String endAt,
        @NotEmpty List<String> participantIds, // users that should attend (creator added automatically)
        Integer remindBeforeMinutes
) {}
