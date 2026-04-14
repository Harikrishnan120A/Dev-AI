package com.devmind.tracker.repository;

import com.devmind.tracker.model.ScoreSnapshot;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ScoreSnapshotRepository extends JpaRepository<ScoreSnapshot, Long> {

    List<ScoreSnapshot> findByUser_IdOrderByCreatedAtAsc(Long userId);

    Optional<ScoreSnapshot> findFirstByUser_IdOrderByCreatedAtDesc(Long userId);
}
