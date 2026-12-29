package com.repospec.github.Service;

import com.repospec.github.dataaccess.RepositoryDataAccess;
import com.repospec.github.dataaccess.RepositoryReactionDataAccess;
import com.repospec.github.dto.ReactionStatusResponse;
import com.repospec.github.entity.RepositoryReaction;
import com.repospec.github.entity.RepositoryReaction.ReactionType;
import com.repospec.github.exceptionhandling.ResourceNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
public class RepositoryReactionService {

    private final RepositoryReactionDataAccess reactionDataAccess;
    private final RepositoryDataAccess repositoryDataAccess;

    public RepositoryReactionService(
            RepositoryReactionDataAccess reactionDataAccess,
            RepositoryDataAccess repositoryDataAccess) {
        this.reactionDataAccess = reactionDataAccess;
        this.repositoryDataAccess = repositoryDataAccess;
    }

    private void ensureRepoExists(UUID repoId) {
        if (!repositoryDataAccess.existsById(repoId)) {
            throw new ResourceNotFoundException("Repository not found");
        }
    }

    private ReactionStatusResponse buildStatusResponse(UUID repoId, UUID userId) {
        long likesCount = reactionDataAccess.countByRepositoryIdAndReactionType(repoId, ReactionType.LIKE);
        long dislikesCount = reactionDataAccess.countByRepositoryIdAndReactionType(repoId, ReactionType.DISLIKE);

        ReactionType userReaction = null;
        if (userId != null) {
            userReaction = reactionDataAccess.findByRepositoryIdAndUserId(repoId, userId)
                    .map(RepositoryReaction::getReactionType)
                    .orElse(null);
        }

        return new ReactionStatusResponse(
                likesCount,
                dislikesCount,
                userReaction == ReactionType.LIKE,
                userReaction == ReactionType.DISLIKE,
                userReaction != null ? userReaction.name() : null
        );
    }

    public ReactionStatusResponse getReactionStatus(UUID repoId, UUID userId) {
        ensureRepoExists(repoId);
        return buildStatusResponse(repoId, userId);
    }

    @Transactional
    public ReactionStatusResponse toggleReaction(UUID repoId, UUID userId, ReactionType targetType) {
        ensureRepoExists(repoId);
        Optional<RepositoryReaction> existing = reactionDataAccess.findByRepositoryIdAndUserId(repoId, userId);

        if (existing.isPresent()) {
            RepositoryReaction reaction = existing.get();
            if (reaction.getReactionType() == targetType) {
                reactionDataAccess.delete(reaction);
            } else {
                reaction.setReactionType(targetType);
                reactionDataAccess.save(reaction);
            }
        } else {
            RepositoryReaction reaction = new RepositoryReaction();
            reaction.setRepositoryId(repoId);
            reaction.setUserId(userId);
            reaction.setReactionType(targetType);
            reactionDataAccess.save(reaction);
        }

        return buildStatusResponse(repoId, userId);
    }

    @Transactional
    public ReactionStatusResponse removeReaction(UUID repoId, UUID userId) {
        ensureRepoExists(repoId);
        reactionDataAccess.findByRepositoryIdAndUserId(repoId, userId)
                .ifPresent(reactionDataAccess::delete);
        return buildStatusResponse(repoId, userId);
    }
}
