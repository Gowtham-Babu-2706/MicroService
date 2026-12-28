
package com.repospec.auth.security;

import com.repospec.auth.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.UUID;

@Component
public class OAuthSuccessHandler implements AuthenticationSuccessHandler {

    @Value("${app.frontend.url}")
    private String frontendUrl;

    private final OAuth2AuthorizedClientService authorizedClientService;
    private final AuthService authService;
    private final SecretStringCodec secretStringCodec;

    public OAuthSuccessHandler(
            OAuth2AuthorizedClientService authorizedClientService,
            AuthService authService,
            SecretStringCodec secretStringCodec) {

        this.authorizedClientService = authorizedClientService;
        this.authService = authService;
        this.secretStringCodec = secretStringCodec;
    }

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication) throws IOException {

        System.out.println("========== GITHUB CALLBACK ==========");
        System.out.println("CALLBACK REQUEST: " + request.getRequestURI());

        // 1. Retrieve the existing session
        HttpSession session = request.getSession(false);

        if (session == null) {
            throw new IllegalStateException("The Session Is Lost");
        }

        // 2. Retrieve the user ID saved during GitHub connect
        Object userIdAttribute =
                session.getAttribute("GITHUB_CONNECT_USER_ID");

        System.out.println("SESSION EXISTS: true");
        System.out.println("CONNECT USER ATTRIBUTE EXISTS: "
                + (userIdAttribute != null));

        if (userIdAttribute == null) {
            throw new IllegalStateException(
                    "Github Connection Request not Found"
            );
        }

        String userId = userIdAttribute.toString();

        // 3. Remove the attribute after retrieving it
        session.removeAttribute("GITHUB_CONNECT_USER_ID");

        System.out.println("CONNECT USER ID RETRIEVED: true");

        // 4. Validate OAuth authentication
        if (!(authentication instanceof OAuth2AuthenticationToken authenticationToken)) {
            throw new IllegalStateException("Invalid OAuth Authentication");
        }

        OAuth2User oAuth2User =
                (OAuth2User) authenticationToken.getPrincipal();

        String login = oAuth2User.getAttribute("login");
        String profileUrl = oAuth2User.getAttribute("html_url");
        Integer githubIdValue = oAuth2User.getAttribute("id");

        if (githubIdValue == null || login == null) {
            throw new IllegalStateException(
                    "Required Github Information is Missing"
            );
        }

        Long githubId = githubIdValue.longValue();

        // 5. Retrieve GitHub access token
        OAuth2AuthorizedClient authorizedClient =
                authorizedClientService.loadAuthorizedClient(
                        authenticationToken.getAuthorizedClientRegistrationId(),
                        authenticationToken.getName()
                );

        if (authorizedClient == null ||
                authorizedClient.getAccessToken() == null) {

            throw new IllegalStateException(
                    "Github Access Token Is Missing"
            );
        }

        String accessToken =
                authorizedClient.getAccessToken().getTokenValue();

        // 6. Encrypt GitHub access token
        String secureAccessToken;

        try {
            secureAccessToken = secretStringCodec.encode(accessToken);
        } catch (Exception e) {
            throw new RuntimeException(
                    "GitHub Token Encryption Failed", e
            );
        }

        // 7. Save GitHub account against the logged-in RepoSpec user
        authService.connectGithubAccount(
                UUID.fromString(userId),
                githubId,
                login,
                profileUrl,
                secureAccessToken
        );

        // 8. Redirect to frontend
        response.sendRedirect(
                frontendUrl + "/github-connected"
        );
    }
}
