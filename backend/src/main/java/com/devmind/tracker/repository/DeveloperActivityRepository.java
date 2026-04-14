package com.devmind.tracker.repository;

import com.devmind.tracker.model.DeveloperActivity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DeveloperActivityRepository extends JpaRepository<DeveloperActivity, Long> {

    long countByUser_Id(Long userId);

    List<DeveloperActivity> findTop100ByUser_IdOrderByCreatedAtDesc(Long userId);

    List<DeveloperActivity> findByUser_IdOrderByCreatedAtAsc(Long userId);
}
