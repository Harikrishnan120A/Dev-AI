package com.devmind.optimization.dto;

import jakarta.validation.constraints.NotBlank;

public record CodeOptimizationRequest(
        @NotBlank(message = "Code is required") String code,
        String goal
) {
}
