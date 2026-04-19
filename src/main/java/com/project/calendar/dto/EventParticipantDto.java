package com.project.calendar.dto;

import com.project.calendar.ParticipantRole;
import com.project.calendar.RsvpStatus;

// participant projection for responses
public record EventParticipantDto(
        String id,
        String login,
        ParticipantRole role,
        RsvpStatus rsvpStatus
) {}
