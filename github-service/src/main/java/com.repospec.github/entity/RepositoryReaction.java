package com.repospec.github.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "repository_reactions",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_repo_user_reaction",
                        columnNames = {"repository_id", "user_id"}
                )
        },
        indexes = {
                @Index(name = "idx_reaction_repo_id", columnList = "repository_id")
        }
)
@Getter
@Setter
public class RepositoryReaction {

    public enum ReactionType {
        LIKE,
        DISLIKE
    }

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "repository_id", nullable = false)
    private UUID repositoryId;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Enumerated(EnumType.STRING)
    @Column(name = "reaction_type", nullable = false, length = 16)
    private ReactionType reactionType;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;

    @PrePersist
    public void onCreate() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    public void onUpdate() {
        this.updatedAt = Instant.now();
    }
}
