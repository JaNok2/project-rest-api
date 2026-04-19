package com.project.calendar.dto;

import jakarta.validation.constraints.NotBlank;

// request DTO for rescheduling time window
public record EventRescheduleRequest(
        @NotBlank String startAt,
        @NotBlank String endAt
) {}
