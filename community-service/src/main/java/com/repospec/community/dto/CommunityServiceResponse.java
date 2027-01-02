package com.repospec.community.dto;

import lombok.*;

import java.util.UUID;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CommunityServiceResponse {

    private String username;
    private UUID userid;
    private String email;
    private String githubUsername;
}
