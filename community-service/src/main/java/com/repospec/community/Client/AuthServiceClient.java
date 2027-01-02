package com.repospec.community.Client;

import com.repospec.community.dto.CommunityServiceResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.UUID;

@FeignClient(name = "auth-service",url="${app.auth.auth-service.url}")
public interface AuthServiceClient {

    @GetMapping("/internal/user/{{userId}}/me")
     CommunityServiceResponse me(@PathVariable UUID userId, @RequestHeader("X-Internal-Service-Key") String provideSecret);
}
