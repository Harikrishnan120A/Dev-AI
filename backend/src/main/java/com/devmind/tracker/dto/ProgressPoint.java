package com.devmind.tracker.dto;

import java.time.LocalDateTime;

public record ProgressPoint(
        LocalDateTime timestamp,
        double overallScore
) {
}
