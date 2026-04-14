package com.devmind.tracker.controller;

import com.devmind.common.ApiResponse;
import com.devmind.tracker.dto.*;
import com.devmind.tracker.service.DeveloperTrackerService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Validated
@RestController
@RequestMapping("/api/v1/tracker")
public class DeveloperTrackerController {

    private final DeveloperTrackerService trackerService;

    public DeveloperTrackerController(DeveloperTrackerService trackerService) {
        this.trackerService = trackerService;
    }

    @PostMapping("/users")
    public ResponseEntity<ApiResponse<UserResponse>> createUser(@Valid @RequestBody CreateUserRequest request) {
        UserResponse response = trackerService.createUser(request);
        return ResponseEntity.ok(ApiResponse.ok("User created successfully", response));
    }

    @PostMapping("/activities")
    public ResponseEntity<ApiResponse<ActivityLogResponse>> logActivity(@Valid @RequestBody LogActivityRequest request) {
        ActivityLogResponse response = trackerService.logActivity(request);
        return ResponseEntity.ok(ApiResponse.ok("Activity logged successfully", response));
    }

    @PostMapping("/scores")
    public ResponseEntity<ApiResponse<ScoreSnapshotResponse>> saveScore(@Valid @RequestBody CreateScoreSnapshotRequest request) {
        ScoreSnapshotResponse response = trackerService.saveScoreSnapshot(request);
        return ResponseEntity.ok(ApiResponse.ok("Score snapshot saved successfully", response));
    }

    @GetMapping("/users/{userId}/summary")
    public ResponseEntity<ApiResponse<UserProgressResponse>> getUserSummary(@PathVariable Long userId) {
        UserProgressResponse response = trackerService.getUserProgress(userId);
        return ResponseEntity.ok(ApiResponse.ok("User progress summary fetched", response));
    }

    @GetMapping("/users/{userId}/activities")
    public ResponseEntity<ApiResponse<List<ActivityLogResponse>>> getRecentActivities(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int limit) {
        List<ActivityLogResponse> response = trackerService.getRecentActivities(userId, limit);
        return ResponseEntity.ok(ApiResponse.ok("Recent activities fetched", response));
    }
}
