package com.hanyahunya.integration.adapter.out.persistence;

import com.hanyahunya.integration.application.port.out.SaveSocialCredentialPort;
import com.hanyahunya.integration.domain.SocialCredential;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class SocialCredentialPersistenceAdapter implements SaveSocialCredentialPort {

    private final SocialCredentialRepository socialCredentialRepository;

    @Override
    public void saveOrUpdate(SocialCredential credential) {
        socialCredentialRepository.findByProviderAndProviderSub(
                credential.getProvider(),
                credential.getProviderSub()
        ).ifPresentOrElse(
                existingCredential -> {
                    // Update existing credential
                    log.info("Updating credential for provider: {}, sub: {}", credential.getProvider(), credential.getProviderSub());
                    socialCredentialRepository.save(existingCredential);
                },
                () -> {
                    // Insert new credential
                    log.info("Saving new credential for provider: {}, sub: {}", credential.getProvider(), credential.getProviderSub());
                    socialCredentialRepository.save(credential);
                }
        );
    }
}