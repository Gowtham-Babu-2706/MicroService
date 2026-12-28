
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
            OAuth2AuthorizedClientService authorizedClientService, AuthService authService, SecretStringCodec secretStringCodec) {

        this.authorizedClientService = authorizedClientService;
        this.authService = authService;
        this.secretStringCodec = secretStringCodec;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException {
        HttpSession session = request.getSession(false);

        System.out.println("========== GITHUB CALLBACK ==========");

        if (session == null) {
            System.out.println("SESSION: NULL");
            throw new IllegalStateException("The Session Is Lost");
        }

        System.out.println("SESSION EXISTS: true");

        Object userIdAttribute =
                session.getAttribute("GITHUB_CONNECT_USER_ID");

        System.out.println("CONNECT USER ATTRIBUTE EXISTS: "
                + (userIdAttribute != null));

        if (userIdAttribute == null) {
            throw new IllegalStateException(
                    "Github Connection Request not Found"
            );
        }

        String userId = userIdAttribute.toString();

        session.removeAttribute("GITHUB_CONNECT_USER_ID");

        System.out.println("CONNECT USER ID RETRIEVED: true");
        if(session == null)
        {
            throw new IllegalStateException("The Session Is Lost");
        }
        String user_id = (String) session.getAttribute("GITHUB_CONNECT_USER_ID");
        session.removeAttribute("GITHUB_CONNECT_USER_ID");

        if(user_id == null)
        {
            throw new IllegalStateException("Github Connection Request not Found");
        }

        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
        assert oAuth2User != null;
        String login = oAuth2User.getAttribute("login");
        String profileUrl = oAuth2User.getAttribute("html_url");
        Integer githubIdValue = oAuth2User.getAttribute("id");

        if(githubIdValue == null || login == null)
        {
            throw new IllegalStateException("Required Github Information is Missing");
        }

        Long githubId = githubIdValue.longValue();

        if(!(authentication instanceof OAuth2AuthenticationToken authenticationToken))
        {
            throw new IllegalStateException("Invalid Auth Authetication");
        }

        OAuth2AuthorizedClient oAuth2AuthorizedClient = authorizedClientService.loadAuthorizedClient(authenticationToken.getAuthorizedClientRegistrationId(),authenticationToken.getName());

        if(oAuth2AuthorizedClient==null || oAuth2AuthorizedClient.getAccessToken() ==null)
        {
            throw  new IllegalStateException("Github Access Token Is missing");
        }

        String accessToken = oAuth2AuthorizedClient.getAccessToken().getTokenValue();
        String secureAccessToken;
        try{
            secureAccessToken = secretStringCodec.encode(accessToken);
        } catch (Exception e) {
            throw new RuntimeException("The Codec Convertion Fails"+e.getMessage());
        }

        authService.connectGithubAccount(UUID.fromString(user_id),githubId,login,profileUrl,secureAccessToken);


        response.sendRedirect(frontendUrl+"/github-connected");

    }
}
