package com.hanyahunya.integration.application.port.in;

import com.hanyahunya.integration.domain.Provider;

public interface HandleSocialAuthCodeUseCase {
    void process(Provider provider, String authorizationCode);
}