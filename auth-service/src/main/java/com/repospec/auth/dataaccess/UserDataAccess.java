package com.repospec.auth.dataaccess;

import com.repospec.auth.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserDataAccess extends JpaRepository<UserEntity, UUID> {
    Optional<UserDataAccess> findByEmail(String email);
}
