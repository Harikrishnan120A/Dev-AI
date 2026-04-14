package com.devmind.testcase.service;

import com.devmind.testcase.dto.TestCaseGenerationRequest;
import com.devmind.testcase.dto.TestCaseGenerationResponse;

public interface TestCaseGenerationService {

    TestCaseGenerationResponse generate(TestCaseGenerationRequest request);
}
