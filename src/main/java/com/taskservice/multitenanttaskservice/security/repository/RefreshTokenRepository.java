package com.taskservice.multitenanttaskservice.security.repository;

import com.taskservice.multitenanttaskservice.entity.Users.User;
import com.taskservice.multitenanttaskservice.security.entity.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken,Long> {
    Optional<RefreshToken> findByToken(String token);
    void deleteByUser(User user);
    
    Optional<RefreshToken> findByUser(User user);
}
