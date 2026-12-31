package com.repospec.github.Service;

import com.repospec.github.dataaccess.RepositoryDataAccess;
import com.repospec.github.dto.GitHubResponse;
import com.repospec.github.dto.GithubRepositoryRequest;
import com.repospec.github.dto.GithubRepositoryResponse;
import com.repospec.github.dto.GithubTokenResponse;
import com.repospec.github.entity.GithubRepository;
import com.repospec.github.exceptionhandling.ResourceNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.data.jpa.domain.Specification;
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

    public List<GitHubResponse> fetchAllRepoFromGitHub(GithubTokenResponse response) {
        String token = response.getAccessToken();


        if(token == null || token.isBlank())
        {
            throw new IllegalArgumentException("Github Token Is Missing");
        }

        List<GitHubResponse> allRepos = new ArrayList<>();
        int page =1;
        int perPage =100;
        while(true)
        {
            int finalPage = page;
            List<GitHubResponse> repos =restClient.get()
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



    public GithubRepositoryResponse saveRepository(GithubRepositoryRequest repo, UUID userId) {
        Instant fetchedAt = Instant.now();
        GithubRepository githubRepository = repositoryDataAccess
                .findByUserIdAndGithubRepositoryId(userId, repo.getGithubRepositoryId())
                .orElseGet(GithubRepository::new);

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
        GithubRepository saved = repositoryDataAccess.save(githubRepository);
        return toResponse(saved);
    }

    private GithubRepositoryResponse toResponse(GithubRepository repo) {
        GithubRepositoryResponse response = new GithubRepositoryResponse();
        response.setId(repo.getId());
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

    public List<GithubRepositoryResponse> getAllMyRepositories(UUID userId) {
        return repositoryDataAccess.findAllByUserId(userId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public GithubRepositoryResponse getRepositoryById(UUID id, UUID requesterId) {
        GithubRepository repo = repositoryDataAccess.findById(id).orElseThrow(()-> new ResourceNotFoundException("The Repository didnt exist"));
        if (Boolean.TRUE.equals(repo.getIsPrivate()) && (requesterId == null || !repo.getUserId().equals(requesterId))) {
            throw new ResourceNotFoundException("The Repository didnt exist");
        }
        return toResponse(repo);
    }


    @Transactional
    public void deleteRepositoryById(UUID id, UUID userId) {
        GithubRepository githubRepository = repositoryDataAccess.findByUserIdAndId(userId,id).orElseThrow(()->new ResourceNotFoundException("the Repository Not Found"));
        repositoryDataAccess.delete(githubRepository);
    }

    public List<GithubRepositoryResponse> getRepositoryBySearch(
            String name,
            String language,
            Integer star,
            Integer forks,
            Boolean isFork,
            String branch) {
        Specification<GithubRepository> spec = GithubRepositorySpecification.isPrivate(false);

        if(name != null && !name.isBlank())
        {
            spec = spec.and(
                    GithubRepositorySpecification.hasName(name)
                            .or(GithubRepositorySpecification.hasDescription(name))
            );
        }

        if(language != null && !language.isBlank())
        {
            spec = spec.and(GithubRepositorySpecification.hasLanguage(language));
        }
        if(star != null)
        {
            spec = spec.and(GithubRepositorySpecification.minStars(star));
        }
        if(forks != null)
        {
            spec = spec.and(GithubRepositorySpecification.minForks(forks));
        }
        if(isFork != null)
        {
            spec = spec.and(GithubRepositorySpecification.isFork(isFork));
        }
        if(branch != null && !branch.isBlank())
        {
            spec = spec.and(GithubRepositorySpecification.hasDefaultBranch(branch));
        }

        return repositoryDataAccess.findAll(spec)
                .stream()
                .map(this::toResponse)
                .toList();
    }

}
