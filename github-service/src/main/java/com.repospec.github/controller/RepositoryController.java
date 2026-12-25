package com.repospec.github.controller;

import com.repospec.github.client.AuthServiceClient;
import com.repospec.github.dto.GithubTokenResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/github/repositories")
public class RepositoryController {

    private final AuthServiceClient authServiceClient;

    @Value("${app.internal.service-secret}")
    private String serviceSecret;

    public RepositoryController(AuthServiceClient authServiceClient) {
        this.authServiceClient = authServiceClient;
    }

    @GetMapping("/")
    public ResponseEntity<GithubTokenResponse> getuserid(@AuthenticationPrincipal  Jwt jwt)
    {

        UUID userId = UUID.fromString(jwt.getSubject());

        GithubTokenResponse githubTokenResponse = authServiceClient.getGithubToken(userId,serviceSecret);
        return ResponseEntity.ok(githubTokenResponse);

    }

}
