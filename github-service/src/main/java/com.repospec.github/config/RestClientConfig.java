package com.repospec.github.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {
    public RestClient authServiceRestClient(@Value("${app.auth.auth-service.url}") String authServiceUrl)
    {
        return RestClient.builder().baseUrl(authServiceUrl).build();
    }
}
