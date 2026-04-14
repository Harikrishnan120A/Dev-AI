package com.devmind.codegen.dto;

import java.util.List;

public record CodeGenerationResponse(
        String language,
        String generatedCode,
        List<String> designNotes
) {
}
