package com.hanyahunya.integration.adapter.out.persistence;

import com.hanyahunya.integration.domain.Provider;
import com.hanyahunya.integration.domain.SocialCredential;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SocialCredentialRepository extends JpaRepository<SocialCredential, Long> {
    Optional<SocialCredential> findByProviderAndProviderSub(Provider provider, String providerSub);
}
