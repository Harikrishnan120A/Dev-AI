package com.devmind.tracker.repository;

import com.devmind.tracker.model.DevMindUser;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DevMindUserRepository extends JpaRepository<DevMindUser, Long> {

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);
}
