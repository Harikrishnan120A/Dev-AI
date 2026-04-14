package com.devmind.tracker.dto;

import java.time.LocalDateTime;

public record ScoreSnapshotResponse(
        Long id,
        Long userId,
        int readability,
        int efficiency,
        int maintainability,
        String skillLevel,
        LocalDateTime createdAt
) {
}
