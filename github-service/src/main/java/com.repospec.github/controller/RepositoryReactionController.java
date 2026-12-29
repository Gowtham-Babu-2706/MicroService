package com.repospec.github.controller;

import com.repospec.github.Service.RepositoryReactionService;
import com.repospec.github.dto.ReactionStatusResponse;
import com.repospec.github.entity.RepositoryReaction.ReactionType;
import com.repospec.github.exceptionhandling.UnauthorizedException;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/github/repositories/{repoId}/reactions")
public class RepositoryReactionController {

    private final RepositoryReactionService reactionService;

    public RepositoryReactionController(RepositoryReactionService reactionService) {
        this.reactionService = reactionService;
    }

    private UUID extractOptionalUserId(Jwt jwt) {
        if (jwt == null || jwt.getSubject() == null || jwt.getSubject().isBlank()) {
            return null;
        }
        return UUID.fromString(jwt.getSubject());
    }

    private UUID requireUserId(Jwt jwt) {
        UUID userId = extractOptionalUserId(jwt);
        if (userId == null) {
            throw new UnauthorizedException("User authentication is required");
        }
        return userId;
    }

    @GetMapping
    public ResponseEntity<ReactionStatusResponse> getReactionStatus(
            @PathVariable UUID repoId,
            @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(reactionService.getReactionStatus(repoId, extractOptionalUserId(jwt)));
    }

    @PostMapping("/like")
    public ResponseEntity<ReactionStatusResponse> toggleLike(
            @PathVariable UUID repoId,
            @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(reactionService.toggleReaction(repoId, requireUserId(jwt), ReactionType.LIKE));
    }

    @PostMapping("/dislike")
    public ResponseEntity<ReactionStatusResponse> toggleDislike(
            @PathVariable UUID repoId,
            @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(reactionService.toggleReaction(repoId, requireUserId(jwt), ReactionType.DISLIKE));
    }

    @DeleteMapping
    public ResponseEntity<ReactionStatusResponse> removeReaction(
            @PathVariable UUID repoId,
            @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(reactionService.removeReaction(repoId, requireUserId(jwt)));
    }
}
