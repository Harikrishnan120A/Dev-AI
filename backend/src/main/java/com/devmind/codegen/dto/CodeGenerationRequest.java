package com.devmind.codegen.dto;

import jakarta.validation.constraints.NotBlank;

public record CodeGenerationRequest(
        @NotBlank(message = "Problem description is required") String problemDescription,
        String language,
        String style
) {
}
