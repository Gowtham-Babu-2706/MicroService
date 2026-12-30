package com.repospec.community.entity;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "community_messages")
public class CommunityMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;


    @Column(name = "user_id",nullable = false)
    private UUID userId;

    @Column(nullable = false,length = 2000)
    private String content;

    @Column(name = "created_at",nullable = false)
    private Instant createdAt;

    @PrePersist
    public void onCreate()
    {
        if(createdAt==null)
        {
            this.createdAt = Instant.now();
        }

    }
}
