// src/main/java/com/project/calendar/dto/RsvpRequest.java
package com.project.calendar.dto;

import com.project.calendar.RsvpStatus;
import jakarta.validation.constraints.NotNull;

public record RsvpRequest(@NotNull RsvpStatus status) {}
