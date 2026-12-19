package com.repospec.auth.dataaccess;

import com.repospec.auth.entity.GithubAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface GitHubAccountDataAccess  extends JpaRepository<GithubAccount, UUID> {
    Optional<GithubAccount> findByGithubId(long githubId);
    boolean existsByUser_Id(UUID userId);
    boolean existsByGithubId(long githubId);
}
