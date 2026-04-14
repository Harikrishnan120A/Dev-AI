package com.devmind.codegen.controller;

import com.devmind.codegen.dto.CodeGenerationRequest;
import com.devmind.codegen.dto.CodeGenerationResponse;
import com.devmind.codegen.service.CodeGenerationService;
import com.devmind.common.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/code-generation")
public class CodeGenerationController {

    private final CodeGenerationService codeGenerationService;

    public CodeGenerationController(CodeGenerationService codeGenerationService) {
        this.codeGenerationService = codeGenerationService;
    }

    @PostMapping("/generate")
    public ResponseEntity<ApiResponse<CodeGenerationResponse>> generateCode(@Valid @RequestBody CodeGenerationRequest request) {
        CodeGenerationResponse response = codeGenerationService.generateCode(request);
        return ResponseEntity.ok(ApiResponse.ok("Code generated successfully", response));
    }
}
