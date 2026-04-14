package com.devmind.quality.dto;

import java.util.List;

public record CodeQualityResponse(
        int readability,
        int efficiency,
        int maintainability,
        List<String> improvementSuggestions
) {
}
