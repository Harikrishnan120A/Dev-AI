package com.devmind.tracker.service;

import com.devmind.common.exception.ResourceNotFoundException;
import com.devmind.tracker.dto.*;
import com.devmind.tracker.model.DevMindUser;
import com.devmind.tracker.model.DeveloperActivity;
import com.devmind.tracker.model.ScoreSnapshot;
import com.devmind.tracker.repository.DevMindUserRepository;
import com.devmind.tracker.repository.DeveloperActivityRepository;
import com.devmind.tracker.repository.ScoreSnapshotRepository;
import jakarta.transaction.Transactional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional
public class DeveloperTrackerServiceImpl implements DeveloperTrackerService {

    private final DevMindUserRepository userRepository;
    private final DeveloperActivityRepository activityRepository;
    private final ScoreSnapshotRepository scoreRepository;

    public DeveloperTrackerServiceImpl(DevMindUserRepository userRepository,
                                       DeveloperActivityRepository activityRepository,
                                       ScoreSnapshotRepository scoreRepository) {
        this.userRepository = userRepository;
        this.activityRepository = activityRepository;
        this.scoreRepository = scoreRepository;
    }

    @Override
    public UserResponse createUser(CreateUserRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new DataIntegrityViolationException("Username already exists: " + request.username());
        }
        if (userRepository.existsByEmail(request.email())) {
            throw new DataIntegrityViolationException("Email already exists: " + request.email());
        }

        DevMindUser user = new DevMindUser();
        user.setUsername(request.username().trim());
        user.setEmail(request.email().trim().toLowerCase());

        DevMindUser saved = userRepository.save(user);
        return new UserResponse(saved.getId(), saved.getUsername(), saved.getEmail(), saved.getCreatedAt());
    }

    @Override
    public ActivityLogResponse logActivity(LogActivityRequest request) {
        DevMindUser user = findUserById(request.userId());

        DeveloperActivity activity = new DeveloperActivity();
        activity.setUser(user);
        activity.setModuleName(request.moduleName().trim());
        activity.setActionType(request.actionType().trim());
        activity.setDetails(request.details());
        activity.setSuccessful(request.successful() == null || request.successful());

        DeveloperActivity saved = activityRepository.save(activity);
        return toActivityLogResponse(saved);
    }

    @Override
    public ScoreSnapshotResponse saveScoreSnapshot(CreateScoreSnapshotRequest request) {
        DevMindUser user = findUserById(request.userId());

        ScoreSnapshot snapshot = new ScoreSnapshot();
        snapshot.setUser(user);
        snapshot.setReadability(request.readability());
        snapshot.setEfficiency(request.efficiency());
        snapshot.setMaintainability(request.maintainability());
        snapshot.setSkillLevel(computeSkillLevel(request.readability(), request.efficiency(), request.maintainability()));

        ScoreSnapshot saved = scoreRepository.save(snapshot);
        return toScoreSnapshotResponse(saved);
    }

    @Override
    @Transactional(Transactional.TxType.SUPPORTS)
    public UserProgressResponse getUserProgress(Long userId) {
        DevMindUser user = findUserById(userId);

        List<DeveloperActivity> activities = activityRepository.findByUser_IdOrderByCreatedAtAsc(userId);
        List<ScoreSnapshot> scores = scoreRepository.findByUser_IdOrderByCreatedAtAsc(userId);

        Map<String, Long> moduleUsage = activities.stream()
                .collect(Collectors.groupingBy(DeveloperActivity::getModuleName, LinkedHashMap::new, Collectors.counting()));

        List<String> commonMistakes = activities.stream()
                .filter(a -> !a.isSuccessful())
                .map(DeveloperActivity::getDetails)
                .filter(detail -> detail != null && !detail.isBlank())
                .collect(Collectors.groupingBy(detail -> detail, Collectors.counting()))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue(Comparator.reverseOrder()))
                .limit(5)
                .map(entry -> entry.getKey() + " (" + entry.getValue() + ")")
                .toList();

        List<ProgressPoint> trend = scores.stream()
                .map(score -> new ProgressPoint(score.getCreatedAt(),
                        average(score.getReadability(), score.getEfficiency(), score.getMaintainability())))
                .toList();

        String skillLevel = scoreRepository.findFirstByUser_IdOrderByCreatedAtDesc(userId)
                .map(ScoreSnapshot::getSkillLevel)
                .orElse("Beginner");

        return new UserProgressResponse(
                user.getId(),
                user.getUsername(),
                activityRepository.countByUser_Id(userId),
                moduleUsage,
                commonMistakes,
                skillLevel,
                trend
        );
    }

    @Override
    @Transactional(Transactional.TxType.SUPPORTS)
    public List<ActivityLogResponse> getRecentActivities(Long userId, int limit) {
        findUserById(userId);

        return activityRepository.findTop100ByUser_IdOrderByCreatedAtDesc(userId).stream()
                .limit(Math.max(1, limit))
                .map(this::toActivityLogResponse)
                .toList();
    }

    private DevMindUser findUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
    }

    private ActivityLogResponse toActivityLogResponse(DeveloperActivity activity) {
        return new ActivityLogResponse(
                activity.getId(),
                activity.getUser().getId(),
                activity.getModuleName(),
                activity.getActionType(),
                activity.getDetails(),
                activity.isSuccessful(),
                activity.getCreatedAt()
        );
    }

    private ScoreSnapshotResponse toScoreSnapshotResponse(ScoreSnapshot snapshot) {
        return new ScoreSnapshotResponse(
                snapshot.getId(),
                snapshot.getUser().getId(),
                snapshot.getReadability(),
                snapshot.getEfficiency(),
                snapshot.getMaintainability(),
                snapshot.getSkillLevel(),
                snapshot.getCreatedAt()
        );
    }

    private String computeSkillLevel(int readability, int efficiency, int maintainability) {
        double score = average(readability, efficiency, maintainability);
        if (score < 4.0) {
            return "Beginner";
        }
        if (score < 6.5) {
            return "Intermediate";
        }
        if (score < 8.5) {
            return "Advanced";
        }
        return "Expert";
    }

    private double average(int readability, int efficiency, int maintainability) {
        return (readability + efficiency + maintainability) / 3.0;
    }
}
