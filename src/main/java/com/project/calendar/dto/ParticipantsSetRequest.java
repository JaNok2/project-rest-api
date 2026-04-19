package com.project.calendar.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

// request DTO to replace full participants list
public record ParticipantsSetRequest(
        @NotNull @NotEmpty List<String> participantIds
) {}
