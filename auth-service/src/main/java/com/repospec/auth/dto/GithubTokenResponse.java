package com.repospec.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GithubTokenResponse {
    private String accessToken;
    private String login;
}
