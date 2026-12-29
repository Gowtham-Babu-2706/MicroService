package com.repospec.github.dto;

import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
public class CommentResponse {
    private UUID id;
    private UUID repositoryId;
    private UUID userId;
    private String content;
    private Instant createdAt;
    private Instant updatedAt;
}
