package com.devmind.testcase.dto;

public record TestCaseItem(
        String name,
        String input,
        String expectedOutput,
        String note
) {
}
