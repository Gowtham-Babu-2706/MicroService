package com.repospec.github.client;

import com.repospec.github.dto.GithubTokenResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.UUID;

@Component
public class AuthServiceClient {

    private final RestClient restClient;

    @Value("${app.internal.service-secret}")
    private String serviceSecret;

    public AuthServiceClient(RestClient restClient) {
        this.restClient = restClient;
    }

    public GithubTokenResponse getGitHubToken(UUID userId)
    {
        return restClient.get()
                .uri("/internal/user/{userId}/github-token",userId)
                .header("X-Internal-Service-Key",serviceSecret)
                .retrieve()
                .body(GithubTokenResponse.class);
    }

}
