package com.devmind.bugdetection.dto;

import java.util.List;

public record BugDetectionResponse(
        List<BugIssue> issues,
        String correctedCode
) {
}
