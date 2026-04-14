package com.devmind.quality.dto;

import jakarta.validation.constraints.NotBlank;

public record CodeQualityRequest(
        @NotBlank(message = "Code is required") String code
) {
}
