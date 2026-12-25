package com.repospec.github.Service;

import com.repospec.github.dataaccess.RepositoryDataAccess;
import com.repospec.github.dto.GithubRepositoryResponse;
import com.repospec.github.dto.GithubTokenResponse;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.List;

@Service
public class RepositoryService {

    private final RepositoryDataAccess repositoryDataAccess;
    private final RestClient restClient;

    public RepositoryService(RepositoryDataAccess repositoryDataAccess, RestClient.Builder builder) {
        this.repositoryDataAccess = repositoryDataAccess;
        this.restClient = builder
                .baseUrl("https://api.github.com")
                .defaultHeader("Accept","application/vnd.github.v3+json")
                .defaultHeader("User-Agent","RepoSpec-App")
                .defaultHeader("X-GitHub-API-Version","2026-03-10")
                .build();
    }

    public List<GithubRepositoryResponse> fetchAllRepoFromGitHub(GithubTokenResponse response) {
        String token = response.getAccessToken();


        if(token == null || token.isBlank())
        {
            throw new IllegalArgumentException("Github Token Is Missing");
        }

        List<GithubRepositoryResponse> allRepos = new ArrayList<>();
        int page =1;
        int perPage =100;
        while(true)
        {
            int finalPage = page;
            List<GithubRepositoryResponse> repos =restClient.get()
                    .uri(uriBuilder -> uriBuilder.path("/user/repos").queryParam("per_page",perPage).queryParam("page", finalPage).queryParam("type","all").build())
                    .header("Authorization","Bearer "+token.trim())
                    .retrieve()
                    .body(new ParameterizedTypeReference<>(){});
            if(repos==null || repos.isEmpty())
            {
                break;
            }
            allRepos.addAll(repos);
            if(repos.size()<perPage)
            {
                break;
            }
            page++;
        }
        return allRepos;
    }


}
