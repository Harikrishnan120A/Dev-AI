package com.devmind.tracker.dto;

import java.time.LocalDateTime;

public record ActivityLogResponse(
        Long id,
        Long userId,
        String moduleName,
        String actionType,
        String details,
        boolean successful,
        LocalDateTime createdAt
) {
}
