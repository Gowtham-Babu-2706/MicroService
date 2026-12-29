package com.repospec.github.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "repository_comments")
@Getter
@Setter
public class Comment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "repository_id",nullable = false)
    private UUID repositoryId;

    @Column(name = "user_id",nullable = false)
    private UUID userId;

    @Column(nullable = false,columnDefinition = "TEXT")
    private String content;

    @Column(name = "created_at",updatable = true,nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;

    @PrePersist
    public void onCreate()
    {
        Instant now = Instant.now();
        this.createdAt=now;
        this.updatedAt=now;
    }

    @PreUpdate
    public void onUpdate()
    {
        this.updatedAt=Instant.now();
    }
}
