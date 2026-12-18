package com.repospec.auth.controller;


import com.repospec.auth.dto.AuthResponse;
import com.repospec.auth.dto.LoginRequestDto;
import com.repospec.auth.dto.RegisterRequestDto;
import com.repospec.auth.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping()
public class AuthController {
    private AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    public ResponseEntity<AuthResponse> userRegistration(@RequestBody RegisterRequestDto registerRequest)
    {
        return
    }

    public ResponseEntity<AuthResponse> userLogin(@RequestBody LoginRequestDto loginRequest)
    {

    }
}
