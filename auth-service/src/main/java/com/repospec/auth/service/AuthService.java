package com.repospec.auth.service;

import com.repospec.auth.dataaccess.GitHubAccountDataAccess;
import com.repospec.auth.dataaccess.UserDataAccess;
import com.repospec.auth.dto.AuthResponse;
import com.repospec.auth.dto.ChangePassword;
import com.repospec.auth.dto.LoginRequestDto;
import com.repospec.auth.dto.RegisterRequestDto;
import com.repospec.auth.entity.GithubAccount;
import com.repospec.auth.entity.UserEntity;
import com.repospec.auth.exception.InvalidCredentialsException;
import com.repospec.auth.exception.TokenMissingException;
import com.repospec.auth.exception.UserAlreadyExist;
import com.repospec.auth.exception.UserNotFoundException;
import com.repospec.auth.security.JwtService;
import jakarta.transaction.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.UUID;

@Service
public class AuthService {
    private final UserDataAccess userDataAccess;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final GitHubAccountDataAccess gitHubAccountDataAccess;

    public AuthService(UserDataAccess userDataAccess, PasswordEncoder passwordEncoder, JwtService jwtService, GitHubAccountDataAccess gitHubAccountDataAccess) {
        this.userDataAccess = userDataAccess;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.gitHubAccountDataAccess = gitHubAccountDataAccess;
    }

    public AuthResponse userRegistration(RegisterRequestDto requestData)
    {
        if (userDataAccess.findByEmail(requestData.getEmail()).isPresent()) {
            throw new UserAlreadyExist("User Already Exist");
        }
        UserEntity user = new UserEntity();
        user.setUsername(requestData.getUsername());
        user.setEmail(requestData.getEmail());
        user.setPassword(passwordEncoder.encode(requestData.getPassword()));
        UserEntity saveduser = userDataAccess.save(user);
        AuthResponse response = new AuthResponse();
        response.setUserid(saveduser.getId());
        response.setEmail(saveduser.getEmail());
        response.setToken(jwtService.generateToken(String.valueOf(saveduser.getId())));
        response.setTokentype("Bearer");
        response.setUsername(saveduser.getUsername());
        return response;
    }

    public AuthResponse userLogin(LoginRequestDto requestData) {

        // 1. Check whether user exists
        UserEntity user = userDataAccess.findByEmail(requestData.getEmail())
                .orElseThrow(() ->
                        new UserNotFoundException("User Not Found"));

        // 2. Verify password
        if (!passwordEncoder.matches(
                requestData.getPassword(),
                user.getPassword())) {

            throw new InvalidCredentialsException("Invalid Password Credentials");
        }

        // 3. Generate response
        AuthResponse response = new AuthResponse();

        response.setUserid(user.getId());
        response.setEmail(user.getEmail());
        response.setUsername(user.getUsername());
        response.setToken(jwtService.generateToken(String.valueOf(user.getId())));
        response.setTokentype("Bearer");

        return response;
    }

    public AuthResponse me(String authHeader)
    {
        if(authHeader == null || !authHeader.startsWith("Bearer "))
        {
            throw new TokenMissingException("The Token is Missing / Tampered/ Invalid");
        }
        String token = authHeader.substring(7);
        UUID userid = UUID.fromString(jwtService.extractUserId(token));
        UserEntity user = userDataAccess.findById(userid).orElseThrow(()-> new UserNotFoundException("User Not Found"));

        AuthResponse authResponse = new AuthResponse();
        authResponse.setUsername(user.getUsername());
        authResponse.setEmail(user.getEmail());
        authResponse.setUserid(user.getId());
        authResponse.setTokentype("Bearer");
        authResponse.setToken(token);
        return authResponse;

    }

    public AuthResponse changePassword(ChangePassword changingRequest) {

        UserEntity user = userDataAccess.findByEmail(changingRequest.getEmail()).orElseThrow(()->new UserNotFoundException("User Not Found "));
        if(!Objects.equals(user.getPassword(), passwordEncoder.encode(changingRequest.getOldPassword()))){
            throw new InvalidCredentialsException("the Old Password Not Matching");
        }
        user.setPassword(passwordEncoder.encode(changingRequest.getNewPassword()));
        userDataAccess.save(user);
        AuthResponse authResponse = new AuthResponse(jwtService.generateToken(String.valueOf(user.getId())),"Bearer",user.getUsername(),user.getId(),user.getEmail());
        return authResponse;
    }

    @Transactional
    public void connectGithubAccount(UUID user_id, Long githubId, String login, String profileUrl, String accessToken) {
        UserEntity user = userDataAccess.findById(user_id).orElseThrow(()-> new UserNotFoundException("The User Not Found"));

        if(gitHubAccountDataAccess.existsByUser_Id(user_id))
        {
            throw new IllegalStateException("Github Account Is Already Connected");
        }

        if(gitHubAccountDataAccess.existsByGithubId(githubId))
        {
            throw new IllegalStateException("This Github Account is Already Connected");
        }

        GithubAccount githubAccount = new GithubAccount();
        githubAccount.setUser(user);
        githubAccount.setGitHubProfileUrl(profileUrl);
        githubAccount.setGithubId(githubId);
        githubAccount.setLogin(login);
        githubAccount.setAccessToken(accessToken);

        gitHubAccountDataAccess.save(githubAccount);
    }
}
