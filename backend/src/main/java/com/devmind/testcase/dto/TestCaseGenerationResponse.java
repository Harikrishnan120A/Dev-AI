package com.devmind.testcase.dto;

import java.util.List;

public record TestCaseGenerationResponse(
        List<TestCaseItem> unitTests,
        List<TestCaseItem> edgeCases,
        List<TestCaseItem> sampleOutputs
) {
}
