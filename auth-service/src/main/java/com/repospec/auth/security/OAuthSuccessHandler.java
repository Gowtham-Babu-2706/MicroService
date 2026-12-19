
package com.repospec.auth.security;

import com.repospec.auth.dataaccess.GitHubAccountDataAccess;
import com.repospec.auth.dataaccess.UserDataAccess;
import com.repospec.auth.entity.GithubAccount;
import com.repospec.auth.entity.UserEntity;
import com.repospec.auth.service.AuthService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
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

    private final OAuth2AuthorizedClientService authorizedClientService;
    private final GitHubAccountDataAccess gitHubAccountDataAccess;
    private final UserDataAccess userDataAccess;
    private final AuthService authService;

    public OAuthSuccessHandler(
            OAuth2AuthorizedClientService authorizedClientService,
            GitHubAccountDataAccess gitHubAccountDataAccess,
            UserDataAccess userDataAccess, AuthService authService) {

        this.authorizedClientService = authorizedClientService;
        this.gitHubAccountDataAccess = gitHubAccountDataAccess;
        this.userDataAccess = userDataAccess;
        this.authService = authService;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {
        HttpSession session = request.getSession(false);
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
        String login = oAuth2User.getAttribute("login");
        String profileUrl = oAuth2User.getAttribute("html_url");
        String githubIdValue = oAuth2User.getAttribute("id");

        if(githubIdValue == null || login == null)
        {
            throw new IllegalStateException("Required Github Information is Missing");
        }

        assert githubIdValue != null;
        Long githubId = Long.valueOf(githubIdValue);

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

        authService.connectGithubAccount(UUID.fromString(user_id),githubId,login,profileUrl,accessToken);

    }
}
