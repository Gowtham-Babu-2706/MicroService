package com.repospec.github.controller;

import com.repospec.github.Service.RepositoryService;
import com.repospec.github.client.AuthServiceClient;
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
//
//    1. Repository Fetch & Sync APIs
//    Method	Endpoint	Purpose
//    POST	/repositories/fetch	Fetch all repositories from GitHub and save/update in DB
//    POST	/repositories/fetch/{githubRepoId}	Fetch one specific GitHub repository and save/update

//2. Repository Read APIs
//    Method	Endpoint	Purpose
//    GET	/repositories	Get all repositories of logged-in user
//    GET	/repositories/{id}	Get one repository using our DB repository ID
//    GET	/repositories/github/{githubRepoId}	Get one repository using GitHub repository ID

//3. Repository Search & Filter APIs
//    Method	Endpoint	Purpose
//    GET	/repositories/search?query=spring	Search repositories by name
//    GET	/repositories/language/{language}	Filter by programming language
//    GET	/repositories/visibility/{visibility}	Filter public/private repositories
//    GET	/repositories/sort?by=stars&order=desc	Sort repositories

//4. Repository Management APIs
//    Method	Endpoint	Purpose
//    DELETE	/repositories/{id}	Remove repository from our database
//    DELETE	/repositories	Remove all synced repositories of logged-in user
//    DELETE here only removes local RepoSpec records, not GitHub repositories.

//5. Repository Details / Metadata APIs
//    Method	Endpoint	Purpose
//    GET	/repositories/{id}/readme	Get README content
//    GET	/repositories/{id}/languages	Get repository languages
//    GET	/repositories/{id}/contributors	Get contributors
//    GET	/repositories/{id}/commits	Get recent commits
//    GET	/repositories/{id}/branches	Get branches
//    GET	/repositories/{id}/stats	Get repository statistics

    public RepositoryController(AuthServiceClient authServiceClient, RepositoryService repositoryService) {
        this.authServiceClient = authServiceClient;
        this.repositoryService = repositoryService;
    }

    @PostMapping("/fetch")
    public ResponseEntity<List<GithubRepositoryResponse>> fetchAllRepoFromGitHub(@AuthenticationPrincipal Jwt jwt)
    {
        String jwtSubject = jwt.getSubject();
        assert jwtSubject != null;
        UUID userId = UUID.fromString(jwtSubject);
        GithubTokenResponse githubTokenResponse = authServiceClient.getGithubToken(userId,serviceSecret);
        return ResponseEntity.status(HttpStatus.OK).body(repositoryService.fetchAllRepoFromGitHub(githubTokenResponse));
    }

    @PostMapping("/save/bulk")
    public ResponseEntity<Void> saveAllRepo(@RequestBody List<GithubRepositoryRequest> body,@AuthenticationPrincipal Jwt jwt)
    {
        String subject = jwt.getSubject();
        if(subject == null || subject.isBlank())
        {
            throw new IllegalStateException("the Userid Not Found");
        }
        UUID userId = UUID.fromString(subject);
        repositoryService.saveAllRepo(body,userId);
        return ResponseEntity.status(HttpStatus.CREATED).build();

    }

    @PostMapping("/save")
    public ResponseEntity<Void> saveRepository(@RequestBody GithubRepositoryRequest body,@AuthenticationPrincipal Jwt jwt)
    {
        String subject = jwt.getSubject();
        if(subject == null || subject.isBlank())
        {
            throw new IllegalStateException("the Userid Not Found");
        }
        UUID userId = UUID.fromString(subject);
        repositoryService.saveRepository(body,userId);
        return ResponseEntity.status(HttpStatus.CREATED).build();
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
    public ResponseEntity<GithubRepositoryResponse> getRepositoryById(@PathVariable UUID id)
    {
        return ResponseEntity.status(HttpStatus.OK).body(repositoryService.getRepositoryById(id));
    }


//    @GetMapping
//    public ResponseEntity<List<GithubRepositoryResponse>> getRepositoryBySearch(@RequestParam String name,@RequestParam String language,@RequestParam int star)
//    {
//        List<GithubRepositoryResponse> repositoryResponse = repositoryService.getRepositoryBySearch(name,language,star);
//        return ResponseEntity.status(HttpStatus.OK).body(repositoryResponse);
//
//    }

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
