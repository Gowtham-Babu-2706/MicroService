package com.repospec.auth.service;

import com.repospec.auth.dataaccess.UserDataAccess;
import com.repospec.auth.dto.AuthResponse;
import com.repospec.auth.dto.LoginRequestDto;
import com.repospec.auth.dto.RegisterRequestDto;
import com.repospec.auth.entity.UserEntity;
import com.repospec.auth.exception.InvalidCredentialsException;
import com.repospec.auth.exception.UserAlreadyExist;
import com.repospec.auth.exception.UserNotFoundException;
import com.repospec.auth.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final UserDataAccess userDataAccess;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserDataAccess userDataAccess, PasswordEncoder passwordEncoder,JwtService jwtService) {
        this.userDataAccess = userDataAccess;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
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
        response.setToken(jwtService.generateToken(saveduser.getEmail()));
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
        response.setToken(jwtService.generateToken(user.getEmail()));
        response.setTokentype("Bearer");

        return response;
    }
}
