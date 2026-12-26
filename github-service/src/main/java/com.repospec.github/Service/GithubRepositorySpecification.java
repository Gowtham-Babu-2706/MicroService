package com.repospec.github.Service;

import com.repospec.github.entity.GithubRepository;
import org.springframework.data.jpa.domain.Specification;


import java.time.Instant;

public class GithubRepositorySpecification {

    public static Specification<GithubRepository> hasName(String name) {
        return (root, query, cb) ->
                cb.like(
                        cb.lower(root.get("name")),
                        "%" + name.toLowerCase() + "%"
                );
    }

    public static Specification<GithubRepository> hasFullName(String fullName) {
        return (root, query, cb) ->
                cb.like(
                        cb.lower(root.get("fullName")),
                        "%" + fullName.toLowerCase() + "%"
                );
    }

    public static Specification<GithubRepository> hasLanguage(String language) {
        return (root, query, cb) ->
                cb.equal(
                        cb.lower(root.get("language")),
                        language.toLowerCase()
                );
    }

    public static Specification<GithubRepository> hasDescription(String description) {
        return (root, query, cb) ->
                cb.like(
                        cb.lower(root.get("description")),
                        "%" + description.toLowerCase() + "%"
                );
    }

    public static Specification<GithubRepository> isPrivate(Boolean isPrivate) {
        return (root, query, cb) ->
                cb.equal(root.get("isPrivate"), isPrivate);
    }

    public static Specification<GithubRepository> isFork(Boolean isFork) {
        return (root, query, cb) ->
                cb.equal(root.get("isFork"), isFork);
    }

    public static Specification<GithubRepository> hasDefaultBranch(String branch) {
        return (root, query, cb) ->
                cb.equal(root.get("defaultBranch"), branch);
    }

    public static Specification<GithubRepository> minStars(Integer stars) {
        return (root, query, cb) ->
                cb.greaterThanOrEqualTo(root.get("stars"), stars);
    }

    public static Specification<GithubRepository> maxStars(Integer stars) {
        return (root, query, cb) ->
                cb.lessThanOrEqualTo(root.get("stars"), stars);
    }

    public static Specification<GithubRepository> minForks(Integer forks) {
        return (root, query, cb) ->
                cb.greaterThanOrEqualTo(root.get("forks"), forks);
    }

    public static Specification<GithubRepository> maxForks(Integer forks) {
        return (root, query, cb) ->
                cb.lessThanOrEqualTo(root.get("forks"), forks);
    }

    public static Specification<GithubRepository> minOpenIssues(Integer issues) {
        return (root, query, cb) ->
                cb.greaterThanOrEqualTo(root.get("openIssues"), issues);
    }

    public static Specification<GithubRepository> maxOpenIssues(Integer issues) {
        return (root, query, cb) ->
                cb.lessThanOrEqualTo(root.get("openIssues"), issues);
    }

    public static Specification<GithubRepository> minSize(Long size) {
        return (root, query, cb) ->
                cb.greaterThanOrEqualTo(root.get("size"), size);
    }

    public static Specification<GithubRepository> maxSize(Long size) {
        return (root, query, cb) ->
                cb.lessThanOrEqualTo(root.get("size"), size);
    }

    public static Specification<GithubRepository> createdAfter(Instant date) {
        return (root, query, cb) ->
                cb.greaterThanOrEqualTo(root.get("createdAt"), date);
    }

    public static Specification<GithubRepository> createdBefore(Instant date) {
        return (root, query, cb) ->
                cb.lessThanOrEqualTo(root.get("createdAt"), date);
    }

    public static Specification<GithubRepository> updatedAfter(Instant date) {
        return (root, query, cb) ->
                cb.greaterThanOrEqualTo(root.get("updatedAt"), date);
    }

    public static Specification<GithubRepository> updatedBefore(Instant date) {
        return (root, query, cb) ->
                cb.lessThanOrEqualTo(root.get("updatedAt"), date);
    }

    public static Specification<GithubRepository> pushedAfter(Instant date) {
        return (root, query, cb) ->
                cb.greaterThanOrEqualTo(root.get("pushedAt"), date);
    }

    public static Specification<GithubRepository> pushedBefore(Instant date) {
        return (root, query, cb) ->
                cb.lessThanOrEqualTo(root.get("pushedAt"), date);
    }
}
