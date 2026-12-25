package com.repospec.github.Service;

import com.repospec.github.dataaccess.RepositoryDataAccess;
import com.repospec.github.dto.GithubRepositoryRequest;
import com.repospec.github.dto.GithubRepositoryResponse;
import com.repospec.github.dto.GithubTokenResponse;
import com.repospec.github.entity.GithubRepository;
import com.repospec.github.exceptionhandling.BadRequestException;
import com.repospec.github.exceptionhandling.ForbiddenException;
import com.repospec.github.exceptionhandling.ResourceNotFoundException;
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

    public void saveRepository(GithubRepositoryRequest repo, UUID userId) {
        Instant fetchedAt = Instant.now();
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
        repositoryDataAccess.save(githubRepository);
    }

    public List<GithubRepositoryResponse> getAllMyRepositories(UUID userId) {

        List<GithubRepository> repositories =
                repositoryDataAccess.findAllByUserId(userId);

        List<GithubRepositoryResponse> responses = new ArrayList<>();
        for (GithubRepository repo : repositories) {

            GithubRepositoryResponse response = new GithubRepositoryResponse();

            response.setCloneUrl(repo.getCloneUrl());
            response.setCreatedAt(repo.getCreatedAt());
            response.setDefaultBranch(repo.getDefaultBranch());
            response.setDescription(repo.getDescription());
            response.setForks(repo.getForks());
            response.setFullName(repo.getFullName());
            response.setGithubRepositoryId(repo.getGithubRepositoryId());
            response.setHtmlUrl(repo.getHtmlUrl());
            response.setIsFork(repo.getIsFork());
            response.setIsPrivate(repo.getIsPrivate());
            response.setLanguage(repo.getLanguage());
            response.setName(repo.getName());
            response.setOpenIssues(repo.getOpenIssues());
            response.setPushedAt(repo.getPushedAt());
            response.setSize(repo.getSize());
            response.setStars(repo.getStars());
            response.setUpdatedAt(repo.getUpdatedAt());
            responses.add(response);
        }

        return responses;
    }

    public GithubRepositoryResponse getRepositoryById(UUID id) {
        GithubRepository repo = repositoryDataAccess.findById(id).orElseThrow(()-> new ResourceNotFoundException("The Repository didnt exist"));
        GithubRepositoryResponse response = new GithubRepositoryResponse();
        response.setCloneUrl(repo.getCloneUrl());
        response.setCreatedAt(repo.getCreatedAt());
        response.setDefaultBranch(repo.getDefaultBranch());
        response.setDescription(repo.getDescription());
        response.setForks(repo.getForks());
        response.setFullName(repo.getFullName());
        response.setGithubRepositoryId(repo.getGithubRepositoryId());
        response.setHtmlUrl(repo.getHtmlUrl());
        response.setIsFork(repo.getIsFork());
        response.setIsPrivate(repo.getIsPrivate());
        response.setLanguage(repo.getLanguage());
        response.setName(repo.getName());
        response.setOpenIssues(repo.getOpenIssues());
        response.setPushedAt(repo.getPushedAt());
        response.setSize(repo.getSize());
        response.setStars(repo.getStars());
        response.setUpdatedAt(repo.getUpdatedAt());
        return response;
    }

    public void deleteRepositoryById(UUID id, UUID userId) {
        GithubRepository githubRepository = repositoryDataAccess.findById(id).orElseThrow(()-> new ResourceNotFoundException("Repository Not Found"));
        if(userId.equals(githubRepository.getUserId()))
        {
            repositoryDataAccess.delete(githubRepository);
        }else {
            throw new ForbiddenException("ur Not The User For this Repository");
        }
    }
}
