package com.devmind.tracker.service;

import com.devmind.tracker.dto.*;

import java.util.List;

public interface DeveloperTrackerService {

    UserResponse createUser(CreateUserRequest request);

    ActivityLogResponse logActivity(LogActivityRequest request);

    ScoreSnapshotResponse saveScoreSnapshot(CreateScoreSnapshotRequest request);

    UserProgressResponse getUserProgress(Long userId);

    List<ActivityLogResponse> getRecentActivities(Long userId, int limit);
}
