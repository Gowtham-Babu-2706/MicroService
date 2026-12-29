package com.repospec.github.controller;

import com.repospec.github.Service.CommentService;
import com.repospec.github.dto.CommentResponse;
import com.repospec.github.exceptionhandling.UnauthorizedException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/github/repositories/{repoId}/comments")
public class CommentController {
//    POST	/api/v1/github/repositories/{repoId}/comments	Add a comment
//    GET	/api/v1/github/repositories/{repoId}/comments	Get all comments for a repository
//    GET	/api/v1/github/repositories/{repoId}/comments/{commentId}	Get one comment
//    PUT	/api/v1/github/repositories/{repoId}/comments/{commentId}	Edit your comment
//    DELETE	/api/v1/github/repositories/{repoId}/comments/{commentId}	Delete your comment

    public record CommentRequest(String content) {}

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    private UUID extractUserId(Jwt jwt) {
        if (jwt == null || jwt.getSubject() == null || jwt.getSubject().isBlank()) {
            throw new UnauthorizedException("User authentication is required");
        }
        return UUID.fromString(jwt.getSubject());
    }

    @PostMapping
    public ResponseEntity<CommentResponse> addComment(
            @PathVariable UUID repoId,
            @RequestBody CommentRequest body,
            @AuthenticationPrincipal Jwt jwt)
    {
        UUID userId = extractUserId(jwt);
        CommentResponse response = commentService.addComment(repoId, userId, body != null ? body.content() : null);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<CommentResponse>> getAllComments(@PathVariable UUID repoId)
    {
        List<CommentResponse> responses = commentService.getAllComments(repoId);
        return ResponseEntity.status(HttpStatus.OK).body(responses);
    }

    @GetMapping("/{commentId}")
    public ResponseEntity<CommentResponse> getComment(@PathVariable UUID repoId, @PathVariable UUID commentId)
    {
        return ResponseEntity.status(HttpStatus.OK).body(commentService.getComment(repoId, commentId));
    }

    @PutMapping("/{commentId}")
    public ResponseEntity<CommentResponse> updateComment(
            @PathVariable UUID repoId,
            @PathVariable UUID commentId,
            @RequestBody CommentRequest body,
            @AuthenticationPrincipal Jwt jwt)
    {
        UUID userId = extractUserId(jwt);
        CommentResponse response = commentService.updateComment(repoId, commentId, userId, body != null ? body.content() : null);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @DeleteMapping("/{commentId}")
    public ResponseEntity<Void> deleteComment(
            @PathVariable UUID repoId,
            @PathVariable UUID commentId,
            @AuthenticationPrincipal Jwt jwt)
    {
        UUID userId = extractUserId(jwt);
        commentService.deleteComment(repoId, commentId, userId);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

}
