package com.repospec.github.dataaccess;

import com.repospec.github.entity.GithubRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RepositoryDataAccess extends JpaRepository<GithubRepository, UUID>, JpaSpecificationExecutor<GithubRepository> {
    List<GithubRepository> findAllByUserId(UUID userId);
    Optional<GithubRepository> findByUserIdAndId(UUID userId, UUID id);
    Optional<GithubRepository> findByUserIdAndGithubRepositoryId(UUID userId, Long githubRepositoryId);
}
