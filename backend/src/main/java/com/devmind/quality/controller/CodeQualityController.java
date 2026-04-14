package com.devmind.quality.controller;

import com.devmind.common.ApiResponse;
import com.devmind.quality.dto.CodeQualityRequest;
import com.devmind.quality.dto.CodeQualityResponse;
import com.devmind.quality.service.CodeQualityService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/code-quality")
public class CodeQualityController {

    private final CodeQualityService codeQualityService;

    public CodeQualityController(CodeQualityService codeQualityService) {
        this.codeQualityService = codeQualityService;
    }

    @PostMapping("/analyze")
    public ResponseEntity<ApiResponse<CodeQualityResponse>> analyze(@Valid @RequestBody CodeQualityRequest request) {
        CodeQualityResponse response = codeQualityService.analyze(request);
        return ResponseEntity.ok(ApiResponse.ok("Code quality analysis completed", response));
    }
}
