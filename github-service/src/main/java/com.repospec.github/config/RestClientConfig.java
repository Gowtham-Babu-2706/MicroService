package com.repospec.github.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

    @Bean
    @Scope("prototype")
    public RestClient.Builder authServiceRestClient()
    {
        return RestClient.builder();
    }
}
