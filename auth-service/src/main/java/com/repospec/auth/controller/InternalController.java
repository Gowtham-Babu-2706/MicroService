package com.repospec.auth.controller;

import com.repospec.auth.dataaccess.GitHubAccountDataAccess;
import com.repospec.auth.dataaccess.UserDataAccess;
import com.repospec.auth.dto.CommunityServiceResponse;
import com.repospec.auth.dto.GithubTokenResponse;
import com.repospec.auth.entity.GithubAccount;
import com.repospec.auth.entity.UserEntity;
import com.repospec.auth.exception.UserNotFoundException;
import com.repospec.auth.security.SecretStringCodec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
    private final SecretStringCodec secretStringCodec;
    private final UserDataAccess userDataAccess;

    public InternalController(GitHubAccountDataAccess gitHubAccountDataAccess, SecretStringCodec secretStringCodec, UserDataAccess userDataAccess) {
        this.gitHubAccountDataAccess = gitHubAccountDataAccess;
        this.secretStringCodec = secretStringCodec;
        this.userDataAccess = userDataAccess;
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
        String accessToken = githubAccount.getAccessToken();
        String login = githubAccount.getLogin();
        String secureAccessToken ;
        try{
            secureAccessToken = secretStringCodec.decode(accessToken);
        }catch (Exception e)
        {
            throw new IllegalStateException("the decrytion Failed"+e.getMessage());
        }
        return new GithubTokenResponse(secureAccessToken,login);
    }


    @GetMapping("/user/{userId}/me")
    public CommunityServiceResponse me(@PathVariable UUID userId,@RequestHeader("X-Internal-Service-Key") String provideSecret)
    {
        boolean isValid = MessageDigest.isEqual(serviceSecret.getBytes(StandardCharsets.UTF_8),provideSecret.getBytes(StandardCharsets.UTF_8));
        if(!isValid)
        {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        UserEntity user = userDataAccess.findById(userId).orElseThrow(()-> new UserNotFoundException("User Not Found"));

        CommunityServiceResponse response = new CommunityServiceResponse();
        response.setEmail(user.getEmail());
        response.setGithubUsername(user.getGithubAccount().getLogin());
        response.setUsername(user.getUsername());
        response.setUserid(user.getId());
        return response;
    }


    @GetMapping("/health")
    public ResponseEntity<String> getAuthServicePulse()
    {
        return ResponseEntity.ok("Auth Service is Awake");
    }
}
