package com.repospec.community.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.converter.RsaKeyConverters;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.web.SecurityFilterChain;

import java.io.InputStream;
import java.security.interfaces.RSAPublicKey;

@Configuration
public class SecurityConfig {

    @Value("${app.jwt.public-key-location}")
    private Resource publicKeyResource;


    @Bean
    public RSAPublicKey rsaPublicKey() throws Exception {
        try(InputStream inputStream = publicKeyResource.getInputStream()) {
            return RsaKeyConverters.x509().convert(inputStream);
        }
    }

    @Bean
    public JwtDecoder jwtDecoder(RSAPublicKey rsaPublicKey)
    {
        return NimbusJwtDecoder.withPublicKey(rsaPublicKey).build();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
    {
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(
                        request-> request
                                .requestMatchers("/ws/**", "/ws-native/**", "/internal/**").permitAll()
                                .anyRequest()
                                .authenticated()
                )
                .oauth2ResourceServer(oauth->oauth.jwt(jwt->{}))
                .build();

    }
}
