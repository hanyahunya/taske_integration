package com.hanyahunya.integration.application.service;

import com.hanyahunya.integration.application.factory.SocialCredentialLoaderFactory;
import com.hanyahunya.integration.application.port.in.HandleSocialAuthCodeUseCase;
import com.hanyahunya.integration.application.port.out.LoadSocialCredentialPort;
import com.hanyahunya.integration.application.port.out.SaveSocialCredentialPort;
import com.hanyahunya.integration.domain.Provider;
import com.hanyahunya.integration.domain.SocialCredential;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class HandleSocialAuthCodeService implements HandleSocialAuthCodeUseCase {

    private final SocialCredentialLoaderFactory socialCredentialLoaderFactory;
    private final SaveSocialCredentialPort saveSocialCredentialPort;

    @Override
    public void process(Provider provider, String authorizationCode) {
        LoadSocialCredentialPort loadSocialCredentialPort = socialCredentialLoaderFactory.getSocialCredential(provider);

        SocialCredential credential = loadSocialCredentialPort.loadCredential(authorizationCode);

        saveSocialCredentialPort.saveOrUpdate(credential);
    }
}