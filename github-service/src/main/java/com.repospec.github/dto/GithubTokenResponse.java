package com.repospec.github.dto;


import lombok.Data;



@Data
public class GithubTokenResponse {
    private String accessToken;
    private String login;
}
