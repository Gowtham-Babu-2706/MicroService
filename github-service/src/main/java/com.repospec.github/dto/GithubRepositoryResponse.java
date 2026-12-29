package com.repospec.github.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
public class GithubRepositoryResponse {

    @JsonProperty("id")
    private UUID id;


    private Long githubRepositoryId;

    private String name;

    @JsonProperty("full_name")
    private String fullName;

    @JsonProperty("html_url")
    private String htmlUrl;

    @JsonProperty("clone_url")
    private String cloneUrl;

    @JsonProperty("private")
    private Boolean isPrivate;

    private Long size;

    private String description;

    private String language;

    @JsonProperty("stargazers_count")
    private Integer stars;

    @JsonProperty("forks_count")
    private Integer forks;

    @JsonProperty("open_issues_count")
    private Integer openIssues;

    @JsonProperty("created_at")
    private Instant createdAt;

    @JsonProperty("updated_at")
    private Instant updatedAt;

    @JsonProperty("pushed_at")
    private Instant pushedAt;

    @JsonProperty("default_branch")
    private String defaultBranch;

    @JsonProperty("fork")
    private Boolean isFork;


}
