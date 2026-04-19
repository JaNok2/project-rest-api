package com.project.calendar;

import com.project.calendar.dto.EventParticipantDto;
import com.project.calendar.dto.EventResponse;
import com.project.calendar.dto.EventResponse.SimpleUser;

import java.util.Comparator;
import java.util.List;

// mapper to convert Event entity into EventResponse DTO
public class EventMapper {

    public static EventResponse toDto(Event e) {
        List<EventParticipantDto> parts = e.getParticipants().stream()
                .sorted(Comparator.comparing(p -> p.getUser().getLogin().toLowerCase()))
                .map(p -> new EventParticipantDto(
                        p.getUser().getId(),
                        p.getUser().getLogin(),
                        p.getRole(),
                        p.getRsvpStatus()
                ))
                .toList();

        return new EventResponse(
                e.getId(),
                e.getTitle(),
                e.getDescription(),
                e.getStartAt() == null ? null : e.getStartAt().toString(),
                e.getEndAt() == null ? null : e.getEndAt().toString(),
                e.getStatus(),
                e.getRemindBeforeMinutes(),
                new SimpleUser(e.getCreator().getId(), e.getCreator().getLogin()),
                parts,
                e.getCreatedAt() == null ? null : e.getCreatedAt().toString(),
                e.getUpdatedAt() == null ? null : e.getUpdatedAt().toString()
        );
    }
}
