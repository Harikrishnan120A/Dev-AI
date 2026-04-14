package com.devmind.ai.controller;

import com.devmind.ai.dto.AiStatusResponse;
import com.devmind.ai.service.AiStructuredOutputService;
import com.devmind.common.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/ai")
public class AiIntegrationController {

    private final AiStructuredOutputService aiStructuredOutputService;

    public AiIntegrationController(AiStructuredOutputService aiStructuredOutputService) {
        this.aiStructuredOutputService = aiStructuredOutputService;
    }

    @GetMapping("/status")
    public ResponseEntity<ApiResponse<AiStatusResponse>> status() {
        AiStatusResponse response = new AiStatusResponse(
                aiStructuredOutputService.isConfigured(),
                aiStructuredOutputService.providerName(),
                aiStructuredOutputService.modelName()
        );
        return ResponseEntity.ok(ApiResponse.ok("AI integration status fetched", response));
    }
}
