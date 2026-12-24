package com.repospec.github.dto;

import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;

@Builder
@Data
public class GithubTokenResponse {
    private String accessToken;
}
