package com.devmind.tracker.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "scores")
public class ScoreSnapshot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private DevMindUser user;

    @Column(nullable = false)
    private int readability;

    @Column(nullable = false)
    private int efficiency;

    @Column(nullable = false)
    private int maintainability;

    @Column(nullable = false, length = 30)
    private String skillLevel;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public DevMindUser getUser() {
        return user;
    }

    public void setUser(DevMindUser user) {
        this.user = user;
    }

    public int getReadability() {
        return readability;
    }

    public void setReadability(int readability) {
        this.readability = readability;
    }

    public int getEfficiency() {
        return efficiency;
    }

    public void setEfficiency(int efficiency) {
        this.efficiency = efficiency;
    }

    public int getMaintainability() {
        return maintainability;
    }

    public void setMaintainability(int maintainability) {
        this.maintainability = maintainability;
    }

    public String getSkillLevel() {
        return skillLevel;
    }

    public void setSkillLevel(String skillLevel) {
        this.skillLevel = skillLevel;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
