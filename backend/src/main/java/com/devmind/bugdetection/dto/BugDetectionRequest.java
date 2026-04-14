package com.devmind.bugdetection.dto;

import jakarta.validation.constraints.NotBlank;

public record BugDetectionRequest(
        @NotBlank(message = "Code is required") String code,
        String language
) {
}
