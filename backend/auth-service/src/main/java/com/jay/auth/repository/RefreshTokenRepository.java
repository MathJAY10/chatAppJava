package com.jay.auth.repository;

import com.jay.auth.entity.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
    // TODO: Add methods to find and delete tokens by token string or user
}
