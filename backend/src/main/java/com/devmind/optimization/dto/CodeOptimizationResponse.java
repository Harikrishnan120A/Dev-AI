package com.devmind.optimization.dto;

import java.util.List;

public record CodeOptimizationResponse(
        String optimizedCode,
        List<String> suggestions,
        String estimatedComplexityBefore,
        String estimatedComplexityAfter
) {
}
