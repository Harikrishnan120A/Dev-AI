package com.devmind.testcase.controller;

import com.devmind.common.ApiResponse;
import com.devmind.testcase.dto.TestCaseGenerationRequest;
import com.devmind.testcase.dto.TestCaseGenerationResponse;
import com.devmind.testcase.service.TestCaseGenerationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/test-cases")
public class TestCaseGenerationController {

    private final TestCaseGenerationService testCaseGenerationService;

    public TestCaseGenerationController(TestCaseGenerationService testCaseGenerationService) {
        this.testCaseGenerationService = testCaseGenerationService;
    }

    @PostMapping("/generate")
    public ResponseEntity<ApiResponse<TestCaseGenerationResponse>> generate(
            @Valid @RequestBody TestCaseGenerationRequest request) {
        TestCaseGenerationResponse response = testCaseGenerationService.generate(request);
        return ResponseEntity.ok(ApiResponse.ok("Test cases generated successfully", response));
    }
}
