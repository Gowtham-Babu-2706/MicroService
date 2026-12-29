package com.repospec.github.dataaccess;

import com.repospec.github.entity.RepositoryReaction;
import com.repospec.github.entity.RepositoryReaction.ReactionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface RepositoryReactionDataAccess extends JpaRepository<RepositoryReaction, UUID> {
    Optional<RepositoryReaction> findByRepositoryIdAndUserId(UUID repositoryId, UUID userId);
    long countByRepositoryIdAndReactionType(UUID repositoryId, ReactionType reactionType);
}
