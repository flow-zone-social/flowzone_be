package com.flowzone.auth.internal.repository;

import com.flowzone.user.internal.entity.User;
import com.flowzone.auth.internal.entity.Token;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TokenRepository extends JpaRepository<Token, String> {
    Optional<Token> findByToken(String token);
    Optional<Token> findByUser(User account);
}
