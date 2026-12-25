package com.repospec.auth.controller;

import com.repospec.auth.dataaccess.GitHubAccountDataAccess;
import com.repospec.auth.dto.GithubTokenResponse;
import com.repospec.auth.entity.GithubAccount;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.UUID;

@RestController
@RequestMapping("/internal")
public class InternalController {
    @Value("${app.internal.service-secret}")
    private String serviceSecret;

    private final GitHubAccountDataAccess gitHubAccountDataAccess;

    public InternalController(GitHubAccountDataAccess gitHubAccountDataAccess) {
        this.gitHubAccountDataAccess = gitHubAccountDataAccess;
    }

    @GetMapping("/user/{userId}/github-token")
    public GithubTokenResponse getGitHubToken(@PathVariable UUID userId , @RequestHeader("X-Internal-Service-Key") String provideSecret)
    {
        boolean valid = MessageDigest.isEqual(serviceSecret.getBytes(StandardCharsets.UTF_8),provideSecret.getBytes(StandardCharsets.UTF_8));
        if(!valid)
        {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        GithubAccount githubAccount = gitHubAccountDataAccess.findByUser_Id(userId).orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND,"User Not Found"));
        return new GithubTokenResponse(githubAccount.getAccessToken(),githubAccount.getLogin());
    }
}
