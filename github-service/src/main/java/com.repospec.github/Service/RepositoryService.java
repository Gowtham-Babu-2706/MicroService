package com.repospec.github.Service;

import com.repospec.github.dataaccess.RepositoryDataAccess;
import com.repospec.github.dto.GithubRepositoryRequest;
import com.repospec.github.dto.GithubRepositoryResponse;
import com.repospec.github.dto.GithubTokenResponse;
import com.repospec.github.entity.GithubRepository;
import com.repospec.github.exceptionhandling.BadRequestException;
import jakarta.transaction.Transactional;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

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


    @Transactional
    public void saveAllRepo(List<GithubRepositoryRequest> body, UUID userId) {
        if(body == null || body.isEmpty())
        {
            throw new BadRequestException("There Is no Data In Their");
        }
        Instant fetchedAt = Instant.now();
        List<GithubRepository> allRepos = body.stream().map(
                repo-> {
                    GithubRepository githubRepository = new GithubRepository();
                    githubRepository.setUserId(userId);
                    githubRepository.setCloneUrl(repo.getCloneUrl());
                    githubRepository.setCreatedAt(repo.getCreatedAt());
                    githubRepository.setDefaultBranch(repo.getDefaultBranch());
                    githubRepository.setDescription(repo.getDescription());
                    githubRepository.setFetchedAt(fetchedAt);
                    githubRepository.setForks(repo.getForks());
                    githubRepository.setFullName(repo.getFullName());
                    githubRepository.setGithubRepositoryId(repo.getGithubRepositoryId());
                    githubRepository.setHtmlUrl(repo.getHtmlUrl());
                    githubRepository.setIsFork(repo.getIsFork());
                    githubRepository.setIsPrivate(repo.getIsPrivate());
                    githubRepository.setLanguage(repo.getLanguage());
                    githubRepository.setName(repo.getName());
                    githubRepository.setOpenIssues(repo.getOpenIssues());
                    githubRepository.setPushedAt(repo.getPushedAt());
                    githubRepository.setSize(repo.getSize());
                    githubRepository.setStars(repo.getStars());
                    githubRepository.setUpdatedAt(repo.getUpdatedAt());
                    return githubRepository;
                }).toList();
        repositoryDataAccess.saveAll(allRepos);
    }
}
