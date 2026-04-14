package com.devmind.testcase.dto;

import jakarta.validation.constraints.NotBlank;

public record TestCaseGenerationRequest(
        @NotBlank(message = "Problem description is required") String problemDescription,
        String methodSignature,
        String expectedOutputFormat
) {
}
