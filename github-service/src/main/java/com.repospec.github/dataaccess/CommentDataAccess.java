package com.repospec.github.dataaccess;

import com.repospec.github.entity.Comment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CommentDataAccess extends JpaRepository<Comment, UUID> {
    List<Comment> findAllByRepositoryId(UUID repositoryId);
}
