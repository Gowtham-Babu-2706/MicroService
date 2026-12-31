package com.repospec.community.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MessageResponse {
    private UUID id;
    private UUID userId;
    private String username;
    private String content;
    private Instant createdAt;

}
