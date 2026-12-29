package com.repospec.github.Service;

import com.repospec.github.dataaccess.CommentDataAccess;
import com.repospec.github.dto.CommentResponse;
import com.repospec.github.entity.Comment;
import com.repospec.github.exceptionhandling.BadRequestException;
import com.repospec.github.exceptionhandling.ForbiddenException;
import com.repospec.github.exceptionhandling.ResourceNotFoundException;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class CommentService {

    private final CommentDataAccess commentDataAccess;

    public CommentService(CommentDataAccess commentDataAccess) {
        this.commentDataAccess = commentDataAccess;
    }

    private CommentResponse entityToResponse(Comment comment)
    {
        CommentResponse response = new CommentResponse();
        response.setId(comment.getId());
        response.setUserId(comment.getUserId());
        response.setContent(comment.getContent());
        response.setRepositoryId(comment.getRepositoryId());
        response.setCreatedAt(comment.getCreatedAt());
        response.setUpdatedAt(comment.getUpdatedAt());
        return response;
    }

    private Comment findCommentInRepo(UUID repoId, UUID commentId) {
        Comment comment = commentDataAccess.findById(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("The Comment Not Found"));
        if (!comment.getRepositoryId().equals(repoId)) {
            throw new ResourceNotFoundException("The Comment Not Found");
        }
        return comment;
    }

    public CommentResponse addComment(UUID repoId, UUID userId, String content) {
        if (content == null || content.isBlank()) {
            throw new BadRequestException("Comment content cannot be empty");
        }
        Comment body = new Comment();
        body.setRepositoryId(repoId);
        body.setUserId(userId);
        body.setContent(content.trim());
        Comment comment = commentDataAccess.save(body);
        return entityToResponse(comment);
    }

    public List<CommentResponse> getAllComments(UUID repoId) {
        return commentDataAccess.findAllByRepositoryId(repoId)
                .stream()
                .map(this::entityToResponse)
                .toList();
    }

    public CommentResponse getComment(UUID repoId, UUID commentId) {
        return entityToResponse(findCommentInRepo(repoId, commentId));
    }

    public CommentResponse updateComment(UUID repoId, UUID commentId, UUID userId, String content) {
        if (content == null || content.isBlank()) {
            throw new BadRequestException("Comment content cannot be empty");
        }
        Comment comment = findCommentInRepo(repoId, commentId);
        if (!comment.getUserId().equals(userId)) {
            throw new ForbiddenException("You can only edit your own comment");
        }
        comment.setContent(content.trim());
        comment.setUpdatedAt(Instant.now());
        Comment updated = commentDataAccess.save(comment);
        return entityToResponse(updated);
    }

    public void deleteComment(UUID repoId, UUID commentId, UUID userId) {
        Comment comment = findCommentInRepo(repoId, commentId);
        if (!comment.getUserId().equals(userId)) {
            throw new ForbiddenException("You can only delete your own comment");
        }
        commentDataAccess.delete(comment);
    }
}
