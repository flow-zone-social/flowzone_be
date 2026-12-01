package com.flowzone.auth.internal.repository;

import com.flowzone.auth.internal.entity.AuthProviderCredential;
import com.flowzone.auth.api.AuthProvider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AuthProviderRepository extends JpaRepository<AuthProviderCredential, String> {
    Optional<AuthProviderCredential> findByUser_IdAndProvider(String accountId, AuthProvider provider);
    Optional<AuthProviderCredential> findByProviderAndProviderUserId(AuthProvider provider, String providerUserId);
}
