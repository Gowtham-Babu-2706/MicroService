package com.repospec.auth.service;

import com.repospec.auth.dataaccess.UserDataAccess;
import com.repospec.auth.dto.AuthResponse;
import com.repospec.auth.dto.LoginRequestDto;
import com.repospec.auth.dto.RegisterRequestDto;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final UserDataAccess userDataAccess;

    public AuthService(UserDataAccess userDataAccess) {
        this.userDataAccess = userDataAccess;
    }

    public AuthResponse userRegistration(RegisterRequestDto requestData)
    {

    }

    public AuthResponse userLogin(LoginRequestDto requestData)
    {

    }
}
