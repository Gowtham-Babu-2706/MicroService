package com.repospec.auth.dto;

import lombok.*;

import java.util.UUID;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {
    private String token;
    private String tokentype;
    private String username;
    private UUID userid;
    private String email;
    private boolean githubConnected;
    private String githubUsername;
}
