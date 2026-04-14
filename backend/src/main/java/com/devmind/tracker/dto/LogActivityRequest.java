package com.devmind.tracker.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record LogActivityRequest(
        @NotNull(message = "User id is required") Long userId,
        @NotBlank(message = "Module name is required") String moduleName,
        @NotBlank(message = "Action type is required") String actionType,
        String details,
        Boolean successful
) {
}
