package com.devmind.optimization.controller;

import com.devmind.common.ApiResponse;
import com.devmind.optimization.dto.CodeOptimizationRequest;
import com.devmind.optimization.dto.CodeOptimizationResponse;
import com.devmind.optimization.service.CodeOptimizationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/code-optimization")
public class CodeOptimizationController {

    private final CodeOptimizationService codeOptimizationService;

    public CodeOptimizationController(CodeOptimizationService codeOptimizationService) {
        this.codeOptimizationService = codeOptimizationService;
    }

    @PostMapping("/optimize")
    public ResponseEntity<ApiResponse<CodeOptimizationResponse>> optimize(@Valid @RequestBody CodeOptimizationRequest request) {
        CodeOptimizationResponse response = codeOptimizationService.optimize(request);
        return ResponseEntity.ok(ApiResponse.ok("Optimization analysis completed", response));
    }
}
