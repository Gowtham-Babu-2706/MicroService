package com.repospec.github.controller;

import com.repospec.github.Service.RepositoryService;
import com.repospec.github.client.AuthServiceClient;
import com.repospec.github.dto.GitHubResponse;
import com.repospec.github.dto.GithubRepositoryRequest;
import com.repospec.github.dto.GithubRepositoryResponse;
import com.repospec.github.dto.GithubTokenResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/github/repositories")
public class RepositoryController {

    private final AuthServiceClient authServiceClient;

    private final RepositoryService repositoryService;

    @Value("${app.internal.service-secret}")
    private String serviceSecret;

    public RepositoryController(AuthServiceClient authServiceClient, RepositoryService repositoryService) {
        this.authServiceClient = authServiceClient;
        this.repositoryService = repositoryService;
    }

    @PostMapping("/fetch")
    public ResponseEntity<List<GitHubResponse>> fetchAllRepoFromGitHub(@AuthenticationPrincipal Jwt jwt)
    {
        String jwtSubject = jwt.getSubject();
        assert jwtSubject != null;
        UUID userId = UUID.fromString(jwtSubject);
        GithubTokenResponse githubTokenResponse = authServiceClient.getGithubToken(userId,serviceSecret);
        return ResponseEntity.status(HttpStatus.OK).body(repositoryService.fetchAllRepoFromGitHub(githubTokenResponse));
    }


    @PostMapping("/save")
    public ResponseEntity<GithubRepositoryResponse> saveRepository(@RequestBody GithubRepositoryRequest body,@AuthenticationPrincipal Jwt jwt)
    {
        String subject = jwt.getSubject();
        if(subject == null || subject.isBlank())
        {
            throw new IllegalStateException("the Userid Not Found");
        }
        UUID userId = UUID.fromString(subject);
        return ResponseEntity.status(HttpStatus.CREATED).body(repositoryService.saveRepository(body,userId));
    }

    @GetMapping
    public ResponseEntity<List<GithubRepositoryResponse>> getAllMyRepositories(@AuthenticationPrincipal Jwt jwt)
    {
        String subject = jwt.getSubject();
        if(subject == null || subject.isBlank())
        {
            throw new IllegalStateException("the Userid Not Found");
        }
        UUID userId = UUID.fromString(subject);
        List<GithubRepositoryResponse> repositoryResponses = repositoryService.getAllMyRepositories(userId);
        return ResponseEntity.status(HttpStatus.OK).body(repositoryResponses);
    }
    @GetMapping("/{id}")
    public ResponseEntity<GithubRepositoryResponse> getRepositoryById(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt)
    {
        UUID requesterId = (jwt != null && jwt.getSubject() != null && !jwt.getSubject().isBlank())
                ? UUID.fromString(jwt.getSubject())
                : null;
        return ResponseEntity.status(HttpStatus.OK).body(repositoryService.getRepositoryById(id, requesterId));
    }


    @GetMapping("/search")
    public ResponseEntity<List<GithubRepositoryResponse>> getRepositoryBySearch(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String language,
            @RequestParam(required = false) Integer star,
            @RequestParam(required = false) Integer forks,
            @RequestParam(required = false) Boolean isFork,
            @RequestParam(required = false) String branch)
    {
        List<GithubRepositoryResponse> repositoryResponse = repositoryService.getRepositoryBySearch(name, language, star, forks, isFork, branch);
        return ResponseEntity.status(HttpStatus.OK).body(repositoryResponse);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRepositoryById(@PathVariable UUID id,@AuthenticationPrincipal Jwt jwt)
    {
        String subject = jwt.getSubject();
        if(subject == null || subject.isBlank())
        {
            throw  new IllegalStateException("The Useid Not Found");
        }
        UUID userId = UUID.fromString(subject);
        repositoryService.deleteRepositoryById(id,userId);
        return ResponseEntity.status(HttpStatus.OK).build();
    }



}
