package com.devmind.bugdetection.controller;

import com.devmind.bugdetection.dto.BugDetectionRequest;
import com.devmind.bugdetection.dto.BugDetectionResponse;
import com.devmind.bugdetection.service.BugDetectionService;
import com.devmind.common.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/bug-detection")
public class BugDetectionController {

    private final BugDetectionService bugDetectionService;

    public BugDetectionController(BugDetectionService bugDetectionService) {
        this.bugDetectionService = bugDetectionService;
    }

    @PostMapping("/analyze")
    public ResponseEntity<ApiResponse<BugDetectionResponse>> analyze(@Valid @RequestBody BugDetectionRequest request) {
        BugDetectionResponse response = bugDetectionService.analyze(request);
        return ResponseEntity.ok(ApiResponse.ok("Code analysis completed", response));
    }
}
