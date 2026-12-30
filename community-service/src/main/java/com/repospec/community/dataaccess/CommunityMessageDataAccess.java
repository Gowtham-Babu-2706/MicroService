package com.repospec.community.dataaccess;

import com.repospec.community.entity.CommunityMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Repository
public interface CommunityMessageDataAccess extends JpaRepository<CommunityMessage, UUID> {
    List<CommunityMessage> findTopByCreatedAtOrderByCreatedAtDesc(Instant createdAt);
}
