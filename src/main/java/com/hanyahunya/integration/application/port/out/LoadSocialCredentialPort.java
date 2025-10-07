package com.hanyahunya.integration.application.port.out;

import com.hanyahunya.integration.domain.Provider;
import com.hanyahunya.integration.domain.SocialCredential;

public interface LoadSocialCredentialPort {
    SocialCredential loadCredential(String authorizationCode);
    Provider getProvider(); // 팩토리에서 구현체를 구분하기 위해 추가
}