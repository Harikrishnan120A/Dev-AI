package com.devmind.bugdetection.dto;

public record BugIssue(
        String type,
        String severity,
        String message,
        Integer line
) {
}
