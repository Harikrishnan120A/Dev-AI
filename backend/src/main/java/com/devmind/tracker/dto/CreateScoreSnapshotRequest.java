package com.devmind.tracker.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record CreateScoreSnapshotRequest(
        @NotNull(message = "User id is required") Long userId,
        @Min(value = 0, message = "Readability score must be between 0 and 10")
        @Max(value = 10, message = "Readability score must be between 0 and 10")
        int readability,
        @Min(value = 0, message = "Efficiency score must be between 0 and 10")
        @Max(value = 10, message = "Efficiency score must be between 0 and 10")
        int efficiency,
        @Min(value = 0, message = "Maintainability score must be between 0 and 10")
        @Max(value = 10, message = "Maintainability score must be between 0 and 10")
        int maintainability
) {
}
