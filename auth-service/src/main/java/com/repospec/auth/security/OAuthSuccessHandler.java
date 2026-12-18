
package com.repospec.auth.security;

import com.repospec.auth.dataaccess.GitHubAccountDataAccess;
import com.repospec.auth.dataaccess.UserDataAccess;
import com.repospec.auth.entity.GithubAccount;
import com.repospec.auth.entity.UserEntity;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class OAuthSuccessHandler implements AuthenticationSuccessHandler {

    private final OAuth2AuthorizedClientService authorizedClientService;
    private final GitHubAccountDataAccess gitHubAccountDataAccess;
    private final UserDataAccess userDataAccess;
    private JwtService jwtService;

    public OAuthSuccessHandler(
            OAuth2AuthorizedClientService authorizedClientService,
            GitHubAccountDataAccess gitHubAccountDataAccess,
            UserDataAccess userDataAccess) {

        this.authorizedClientService = authorizedClientService;
        this.gitHubAccountDataAccess = gitHubAccountDataAccess;
        this.userDataAccess = userDataAccess;
    }

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication)
            throws IOException, ServletException {

        OAuth2User oauth2User =
                (OAuth2User) authentication.getPrincipal();

        String email = oauth2User.getAttribute("email");
        String login = oauth2User.getAttribute("login");
        String profileUrl = oauth2User.getAttribute("html_url");

        Number githubIdValue = oauth2User.getAttribute("id");
        Long githubId = githubIdValue.longValue();

        String accessToken = null;

        if (authentication instanceof OAuth2AuthenticationToken oauthToken) {

            OAuth2AuthorizedClient client =
                    authorizedClientService.loadAuthorizedClient(
                            oauthToken.getAuthorizedClientRegistrationId(),
                            oauthToken.getName()
                    );

            if (client != null && client.getAccessToken() != null) {
                accessToken = client.getAccessToken().getTokenValue();
            }
        }

        if (accessToken == null || login == null || githubId == null) {
            throw new IllegalStateException(
                    "Required GitHub authentication information is missing"
            );
        }

        final String token = accessToken;

        GithubAccount githubAccount =
                gitHubAccountDataAccess.findByGithubId(githubId)
                        .orElseGet(() -> {

                            UserEntity user = new UserEntity();

                            user.setUsername(login);
                            user.setEmail(email);

                            UserEntity savedUser =
                                    userDataAccess.save(user);

                            GithubAccount account = new GithubAccount();

                            account.setGithubId(githubId);
                            account.setLogin(login);
                            account.setAccessToken(token);
                            account.setGitHubProfileUrl(profileUrl);

                            account.setUser(savedUser);

                            return gitHubAccountDataAccess.save(account);
                        });

        // Update existing account information
        githubAccount.setAccessToken(token);
        githubAccount.setLogin(login);
        githubAccount.setGitHubProfileUrl(profileUrl);

        gitHubAccountDataAccess.save(githubAccount);

        // Next: Generate your application JWT and redirect to frontend.
        UserEntity userEntity = githubAccount.getUser();

        String jwt = jwtService.generateToken(userEntity.getId().toString());

        String redirectUrl =
                "http://localhost:5173/login-success"
                        + "?token=" + java.net.URLEncoder.encode(
                        jwt, java.nio.charset.StandardCharsets.UTF_8)
                        + "&username=" + java.net.URLEncoder.encode(
                        userEntity.getUsername(),
                        java.nio.charset.StandardCharsets.UTF_8
                );



        response.sendRedirect(redirectUrl);

    }
}
