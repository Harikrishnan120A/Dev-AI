package com.devmind.tracker.dto;

import java.util.List;
import java.util.Map;

public record UserProgressResponse(
        Long userId,
        String username,
        long totalActivities,
        Map<String, Long> moduleUsage,
        List<String> commonMistakes,
        String skillLevel,
        List<ProgressPoint> progressTrend
) {
}
