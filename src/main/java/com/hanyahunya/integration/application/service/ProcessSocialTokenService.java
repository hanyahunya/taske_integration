package com.hanyahunya.integration.application.service;

import com.hanyahunya.integration.application.port.in.ProcessSocialTokenUseCase;
import com.hanyahunya.integration.application.port.out.LoadSocialCredentialPort;
import com.hanyahunya.integration.application.port.out.SaveSocialCredentialPort;
import com.hanyahunya.integration.domain.Provider;
import com.hanyahunya.integration.domain.SocialCredential;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProcessSocialTokenService implements ProcessSocialTokenUseCase {

    // todo: SocialLoginAdapterFactory를 만들어 주입
    private final LoadSocialCredentialPort loadSocialCredentialPort;
    private final SaveSocialCredentialPort saveSocialCredentialPort;

    @Override
    public void process(Provider provider, String authorizationCode) {
        SocialCredential credential = loadSocialCredentialPort.loadCredential(authorizationCode);

        saveSocialCredentialPort.saveOrUpdate(credential);
    }
}