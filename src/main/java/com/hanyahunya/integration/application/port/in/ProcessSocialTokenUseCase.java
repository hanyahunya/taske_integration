package com.hanyahunya.integration.application.port.in;

import com.hanyahunya.integration.domain.Provider;

public interface ProcessSocialTokenUseCase {
    void process(Provider provider, String authorizationCode);
}