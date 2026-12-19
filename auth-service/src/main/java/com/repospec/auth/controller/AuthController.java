package com.repospec.auth.controller;


import com.repospec.auth.dto.AuthResponse;
import com.repospec.auth.dto.ChangePassword;
import com.repospec.auth.dto.LoginRequestDto;
import com.repospec.auth.dto.RegisterRequestDto;
import com.repospec.auth.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> userRegistration(@RequestBody RegisterRequestDto registerRequest)
    {
        AuthResponse authResponse = authService.userRegistration(registerRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(authResponse);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> userLogin(@RequestBody LoginRequestDto loginRequest)
    {
        AuthResponse authResponse = authService.userLogin(loginRequest);
        return  ResponseEntity.status(HttpStatus.OK).body(authResponse);
    }

    @GetMapping("/me")
    public ResponseEntity<AuthResponse> me(@RequestHeader("Authorization") String authHeader)
    {
        AuthResponse authResponse = authService.me(authHeader);
        return ResponseEntity.status(HttpStatus.OK).body(authResponse);
    }

    @PostMapping("/change-password")
    public ResponseEntity<AuthResponse> changePassword(@RequestBody ChangePassword changingRequest)
    {
        AuthResponse authResponse = authService.changePassword(changingRequest);
        return ResponseEntity.status(HttpStatus.OK).body(authResponse);
    }

    @GetMapping("/github/connect")
    public ResponseEntity<Map<String,String>> connectGithub(Principal principal, HttpServletRequest httpServletRequest)
    {
        httpServletRequest.getSession(true).setAttribute("GITHUB_CONNECT_USER_ID",principal.getName());
        return ResponseEntity.ok(Map.of("authorizationUrl","/oauth2/authorization/github"));
    }
}
