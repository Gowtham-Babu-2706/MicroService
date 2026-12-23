package com.repospec.github.dto;

import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;

@Builder
@Data
@RequiredArgsConstructor
public class GithubTokenResponse {
    private String accessToken;
}
