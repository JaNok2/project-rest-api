// src/main/java/com/project/notify/dto/NotificationDto.java
package com.project.notify.dto;

import com.project.notify.NotificationType;
import java.time.Instant;

public record NotificationDto(
        Long id,
        NotificationType type,
        String title,
        String body,
        String eventId,
        Instant createdAt,
        boolean read
) {}
