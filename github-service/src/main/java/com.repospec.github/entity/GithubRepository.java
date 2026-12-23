package com.repospec.github.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "github_repositories",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_user_github_repository",
                        columnNames = {"user_id","github_repository_id"}
                )
        },
        indexes = {
                @Index(name = "idx_repository_user_id",columnList = "user_id")
        }
)
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class GithubRepository {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "user_id",nullable = false)
    private UUID userId;

    @Column(name = "github_repository_id",nullable = false)
    private Long githubRepositoryId;

    @Column(nullable = false)
    private String name;

    @Column(name = "full_name",nullable = false)
    private String fullName;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "html_url")
    private String  htmlUrl;

    @Column(name = "clone_url")
    private String cloneUrl;

    @Column(name = "is_private")
    private Boolean isPrivate;

    @Column(name = "is_fork")
    private Boolean isFork;

    @Column(name = "default_branch")
    private String defaultBranch;


    private String language;

    @Column(name = "forks_count")
    private Integer forks;

    @Column(name = "stargazers_count")
    private Integer stars;

    @Column(name = "open_issues_count")
    private Integer openIssues;

    private Long size;

    @Column(name = "created_at")
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;

    @Column(name = "pushed_at")
    private Instant pushedAt;

    @Column(name = "fetched_at")
    private Instant fetchedAt;
}
